package com.filip.phoneshop.data.models

data class Order(
    val id: String = "",
    val userId: String = "",
    val items: List<CartItem> = emptyList(),
    val total: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val shippingAddress: String = ""
)