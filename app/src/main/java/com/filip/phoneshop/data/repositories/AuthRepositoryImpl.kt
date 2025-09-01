package com.filip.phoneshop.data.repositories

import com.filip.phoneshop.data.models.User
import com.filip.phoneshop.data.remote.FirestoreDataSource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val fs: FirestoreDataSource
) : AuthRepository {

    override fun currentUser(): User? {
        val u = auth.currentUser ?: return null
        return User(uid = u.uid, email = u.email ?: "")
    }

    override suspend fun login(email: String, password: String): Result<User> = runCatching {
        val res = auth.signInWithEmailAndPassword(email, password).await()
        val u = res.user ?: error("No user")
        // read profile or create if missing
        fs.getUser(u.uid) ?: User(uid = u.uid, email = u.email ?: email).also { fs.saveUser(it) }
    }

    override suspend fun register(email: String, password: String): Result<User> = runCatching {
        val res = auth.createUserWithEmailAndPassword(email, password).await()
        val u = res.user ?: error("No user")
        val user = User(uid = u.uid, email = u.email ?: email)
        fs.saveUser(user)
        user
    }

    override fun logout() {
        auth.signOut()
    }
}
