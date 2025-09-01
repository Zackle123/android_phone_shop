package com.filip.phoneshop.data.models

data class CartItem(
    val productId: String,
    val name: String,
    val brand: String,
    val price: Long,
    val imageUrl: String,
    val qty: Int = 1
)
