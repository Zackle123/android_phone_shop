package com.filip.phoneshop.data.repositories

import com.filip.phoneshop.data.models.Product

interface ProductRepository {
    suspend fun getProducts(): Result<List<Product>>
    suspend fun getProduct(id: String): Result<Product>
    suspend fun addProduct(p: Product): Result<String>
    suspend fun updateProduct(id: String, p: Product): Result<Unit>
    suspend fun deleteProduct(id: String): Result<Unit>
}
