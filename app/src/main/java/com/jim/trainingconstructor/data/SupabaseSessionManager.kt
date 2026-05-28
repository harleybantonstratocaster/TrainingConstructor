package com.jim.trainingconstructor.data

import com.jim.trainingconstructor.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient

object SupabaseSessionManager {
    private val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/'),
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim(),
        ) {
            install(Auth)
        }
    }

    fun isConfigured(): Boolean =
        BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

    suspend fun hasActiveSession(): Boolean =
        isConfigured() && client.auth.currentSessionOrNull() != null

    suspend fun signInAnonymously(): AuthUser {
        check(isConfigured()) {
            "Supabase is not configured. Add SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY to local.properties."
        }
        client.auth.signInAnonymously()
        return AuthUser(id = client.auth.currentUserOrNull()?.id ?: "anonymous", displayName = "Anonymous")
    }

    suspend fun accessToken(): String {
        if (!isConfigured()) return ""
        val session = client.auth.currentSessionOrNull() ?: run {
            client.auth.signInAnonymously()
            client.auth.currentSessionOrNull()
        }
        return session?.accessToken ?: BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim()
    }

}

data class AuthUser(
    val id: String,
    val displayName: String,
)
