package com.filip.phoneshop.data.models

data class Product(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val price: Long = 0L,       // <-- pure price, whole number
    val inStock: Boolean = true,
    val imageUrl: String = "",
    val specs: Map<String, String> = emptyMap(),
    val category: String = "phones"
)
