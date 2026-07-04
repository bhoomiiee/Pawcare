package com.pawcare.app.data.repository

import com.pawcare.app.data.SupabaseClient
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRepository {

    suspend fun signUp(email: String, password: String) {
        SupabaseClient.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signIn(email: String, password: String) {
        SupabaseClient.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut() {
        SupabaseClient.auth.signOut()
    }

    fun currentUserId(): String? =
        SupabaseClient.auth.currentUserOrNull()?.id

    fun isLoggedIn(): Boolean =
        SupabaseClient.auth.currentUserOrNull() != null
}
