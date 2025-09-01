package com.filip.phoneshop.data.repositories

import com.filip.phoneshop.data.models.Product
import com.filip.phoneshop.data.remote.FirestoreDataSource

class ProductRepositoryImpl(
    private val fs: FirestoreDataSource
) : ProductRepository {
    override suspend fun getProducts(): Result<List<Product>> = runCatching { fs.listProducts() }
    override suspend fun getProduct(id: String): Result<Product> =
        runCatching { fs.getProduct(id) ?: error("Not found") }
    override suspend fun addProduct(p: Product): Result<String> =
        runCatching { fs.addProduct(p) }
    override suspend fun updateProduct(id: String, p: Product): Result<Unit> =
        runCatching { fs.updateProduct(id, p) }
    override suspend fun deleteProduct(id: String): Result<Unit> =
        runCatching { fs.deleteProduct(id) }
}
