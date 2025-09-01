package com.filip.phoneshop.data.repositories

import com.filip.phoneshop.data.models.User

interface AuthRepository {
    fun currentUser(): User?
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String): Result<User>
    fun logout()
}
