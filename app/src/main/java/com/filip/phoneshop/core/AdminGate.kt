package com.filip.phoneshop.core

import com.google.firebase.auth.FirebaseAuth

object AdminGate {
    const val ADMIN_EMAIL = "admin@gmail.com"
    fun isAdmin(): Boolean {
        val email = FirebaseAuth.getInstance().currentUser?.email ?: return false
        return email.equals(ADMIN_EMAIL, ignoreCase = true)
    }
}
