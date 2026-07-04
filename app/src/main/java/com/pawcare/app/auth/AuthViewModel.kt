package com.pawcare.app.auth

import androidx.lifecycle.ViewModel
import com.pawcare.app.data.repository.AuthRepository

class AuthViewModel : ViewModel() {

    private val repo = AuthRepository()

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        repo.signIn(email, password)
    }

    suspend fun signUp(email: String, password: String): Result<Unit> = runCatching {
        repo.signUp(email, password)
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        repo.signOut()
    }
}
