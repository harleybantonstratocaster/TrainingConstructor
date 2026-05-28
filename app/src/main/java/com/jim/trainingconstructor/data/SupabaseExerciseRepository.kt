package com.jim.trainingconstructor.data

import com.jim.trainingconstructor.BuildConfig
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SupabaseExerciseRepository {
    suspend fun fetchExercises(limit: Int = 20): List<Exercise> =
        withContext(Dispatchers.IO) {
            val supabaseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
            val publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()

            check(supabaseUrl.isNotBlank() && publishableKey.isNotBlank()) {
                "Supabase is not configured. Add SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY to local.properties."
            }

            val safeLimit = limit.coerceIn(1, 50)
            val query =
                "select=source_id,name,category,equipment,level,primary_muscles,preview_image_urls" +
                    "&source=eq.yuhonas/free-exercise-db&order=id.asc&limit=$safeLimit"
            val connection =
                URL("$supabaseUrl/rest/v1/exercises?$query").openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "GET"
                connection.setRequestProperty("apikey", publishableKey)
                connection.setRequestProperty("Authorization", "Bearer ${SupabaseSessionManager.accessToken()}")
                connection.setRequestProperty("Accept", "application/json")

                val responseCode = connection.responseCode
                val responseBody = connection.responseBody(responseCode)

                check(responseCode in 200..299) {
                    "Exercise request failed: HTTP $responseCode $responseBody"
                }

                JSONArray(responseBody).toExercises()
            } finally {
                connection.disconnect()
            }
        }
}

private fun HttpURLConnection.responseBody(responseCode: Int): String =
    if (responseCode in 200..299) {
        inputStream.bufferedReader().use { it.readText() }
    } else {
        errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }

private fun JSONArray.toExercises(): List<Exercise> = buildList {
    for (index in 0 until length()) {
        add(getJSONObject(index).toExercise())
    }
}

private fun JSONObject.toExercise(): Exercise =
    Exercise(
        id = optString("source_id"),
        name = optString("name").ifBlank { "Unnamed exercise" },
        category = optString("category").ifBlank { "exercise" },
        level = optString("level").ifBlank { "unknown" },
        equipment = optNullableString("equipment"),
        primaryMuscles = optStringArray("primary_muscles"),
        previewImageUrl = optStringArray("preview_image_urls").firstOrNull(),
    )

private fun JSONObject.optNullableString(name: String): String? =
    if (isNull(name)) null else optString(name).takeIf { it.isNotBlank() }

private fun JSONObject.optStringArray(name: String): List<String> {
    val array = optJSONArray(name) ?: return emptyList()
    return buildList {
        for (index in 0 until array.length()) {
            array.optString(index).takeIf { it.isNotBlank() }?.let(::add)
        }
    }
}
