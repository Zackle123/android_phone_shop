package com.filip.phoneshop.data.models

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String? = null,
    val phone: String? = null,
    val photoUrl: String? = null
)
