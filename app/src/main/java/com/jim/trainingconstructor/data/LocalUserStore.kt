package com.jim.trainingconstructor.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalUserStore(context: Context) {
    private val preferences =
        context.applicationContext.getSharedPreferences("training_constructor_profile", Context.MODE_PRIVATE)

    fun userName(): String =
        preferences.getString(KEY_USER_NAME, "").orEmpty()

    fun saveUserName(name: String) {
        preferences.edit().putString(KEY_USER_NAME, name.trim()).apply()
    }

    fun userId(): String =
        preferences.getString(KEY_USER_ID, "").orEmpty()

    fun saveSignedInUser(id: String, name: String) {
        preferences.edit()
            .putString(KEY_USER_ID, id)
            .putString(KEY_USER_NAME, name.trim())
            .apply()
    }

    fun latestWorkoutTitle(): String =
        preferences.getString(KEY_WORKOUT_TITLE, "").orEmpty()

    fun latestWorkoutDetails(): String =
        preferences.getString(KEY_WORKOUT_DETAILS, "").orEmpty()

    fun latestWorkoutExercises(): List<SavedExercise> =
        readExercises(KEY_WORKOUT_EXERCISES)

    fun saveWorkout(title: String, details: String, exercises: List<SavedExercise>) {
        preferences.edit()
            .putString(KEY_WORKOUT_TITLE, title.trim())
            .putString(KEY_WORKOUT_DETAILS, details.trim())
            .putString(KEY_WORKOUT_EXERCISES, exercises.toJsonArray().toString())
            .apply()
    }

    fun draftExercises(): List<SavedExercise> =
        readExercises(KEY_DRAFT_EXERCISES)

    private fun readExercises(key: String): List<SavedExercise> {
        val raw = preferences.getString(key, "[]").orEmpty()
        val array = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                add(
                    SavedExercise(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        summary = item.optString("summary"),
                        imageUrl = item.optString("imageUrl").takeIf { it.isNotBlank() },
                    ),
                )
            }
        }
    }

    fun addDraftExercise(exercise: SavedExercise) {
        val current = draftExercises().filterNot { it.id == exercise.id }
        saveDraftExercises(current + exercise)
    }

    fun removeDraftExercise(id: String) {
        saveDraftExercises(draftExercises().filterNot { it.id == id })
    }

    fun clearDraftExercises() {
        preferences.edit().remove(KEY_DRAFT_EXERCISES).apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private fun saveDraftExercises(exercises: List<SavedExercise>) {
        preferences.edit().putString(KEY_DRAFT_EXERCISES, exercises.toJsonArray().toString()).apply()
    }

    private fun List<SavedExercise>.toJsonArray(): JSONArray {
        val array = JSONArray()
        forEach { exercise ->
            array.put(
                JSONObject()
                    .put("id", exercise.id)
                    .put("name", exercise.name)
                    .put("summary", exercise.summary)
                    .put("imageUrl", exercise.imageUrl.orEmpty()),
            )
        }
        return array
    }

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_USER_NAME = "user_name"
        const val KEY_WORKOUT_TITLE = "workout_title"
        const val KEY_WORKOUT_DETAILS = "workout_details"
        const val KEY_WORKOUT_EXERCISES = "workout_exercises"
        const val KEY_DRAFT_EXERCISES = "draft_exercises"
    }
}

data class SavedExercise(
    val id: String,
    val name: String,
    val summary: String,
    val imageUrl: String?,
)
