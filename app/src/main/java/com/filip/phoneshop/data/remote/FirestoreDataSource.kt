package com.filip.phoneshop.data.remote

import com.filip.phoneshop.data.models.Product
import com.filip.phoneshop.data.models.User
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreDataSource(
    private val db: FirebaseFirestore
) {
    // ---------------- USERS ----------------
    suspend fun getUser(uid: String): User? {
        val doc = db.collection("users").document(uid).get().await()
        return if (doc.exists()) doc.toUserOrNull() else null
    }

    suspend fun saveUser(user: User) {
        db.collection("users").document(user.uid).set(user.toMap()).await()
    }

    // ---------------- PRODUCTS ----------------
    suspend fun listProducts(): List<Product> {
        val snap = db.collection("products").get().await()
        return snap.documents.mapNotNull { it.toProductOrNull() }
    }

    suspend fun getProduct(id: String): Product? {
        val doc = db.collection("products").document(id).get().await()
        return if (doc.exists()) doc.toProductOrNull() else null
    }

    suspend fun addProduct(p: Product): String {
        val ref = db.collection("products").document() // auto ID
        ref.set(p.copy(id = ref.id).toMap()).await()
        return ref.id
    }

    suspend fun updateProduct(id: String, p: Product) {
        db.collection("products").document(id).set(p.copy(id = id).toMap()).await()
    }

    suspend fun deleteProduct(id: String) {
        db.collection("products").document(id).delete().await()
    }

    // ---------------- MAPPERS ----------------
    private fun User.toMap(): Map<String, Any?> = mapOf(
        "uid" to uid,
        "email" to email,
        "displayName" to displayName,
        "phone" to phone,
        "photoUrl" to photoUrl
    )

    private fun DocumentSnapshot.toUserOrNull(): User? {
        val d = data ?: return null
        return User(
            uid = id,
            email = (d["email"] as? String).orEmpty(),
            displayName = d["displayName"] as? String,
            phone = d["phone"] as? String,
            photoUrl = d["photoUrl"] as? String
        )
    }

    private fun Product.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "name" to name,
        "brand" to brand,
        "price" to price,         // <-- pure price (Long), as you requested
        "inStock" to inStock,
        "imageUrl" to imageUrl,
        "specs" to specs,
        "category" to category
    )

    private fun DocumentSnapshot.toProductOrNull(): Product? {
        val d = data ?: return null
        return Product(
            id = id,
            name = (d["name"] as? String).orEmpty(),
            brand = (d["brand"] as? String).orEmpty(),
            // expects "price" Long; still tolerates legacy priceCents by dividing
            price = when (val v = d["price"]) {
                is Number -> v.toLong()
                else -> when (val cents = d["priceCents"]) {
                    is Number -> cents.toLong() / 100L
                    else -> 0L
                }
            },
            inStock = (d["inStock"] as? Boolean) ?: true,
            imageUrl = (d["imageUrl"] as? String).orEmpty(),
            specs = (d["specs"] as? Map<*, *>)?.mapNotNull {
                val k = it.key as? String; val v = it.value as? String
                if (k != null && v != null) k to v else null
            }?.toMap() ?: emptyMap(),
            category = (d["category"] as? String).orEmpty()
        )
    }
}
