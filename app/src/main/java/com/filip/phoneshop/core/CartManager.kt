package com.filip.phoneshop.core

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.filip.phoneshop.data.models.CartItem
import com.filip.phoneshop.data.models.Product

object CartManager {
    private val _items = MutableLiveData<List<CartItem>>(emptyList())
    val items: LiveData<List<CartItem>> = _items

    fun add(product: Product, qty: Int = 1) {
        val list = _items.value?.toMutableList() ?: mutableListOf()
        val idx = list.indexOfFirst { it.productId == product.id }
        if (idx >= 0) {
            val cur = list[idx]
            list[idx] = cur.copy(qty = cur.qty + qty)
        } else {
            list.add(
                CartItem(
                    productId = product.id,
                    name = product.name,
                    brand = product.brand,            // <- include brand
                    price = product.price,
                    imageUrl = product.imageUrl,
                    qty = qty
                )
            )
        }
        _items.postValue(list)
    }

    /** Remove the entire item from cart */
    fun remove(productId: String) {
        val list = _items.value?.toMutableList() ?: mutableListOf()
        val filtered = list.filterNot { it.productId == productId }
        _items.postValue(filtered)
    }

    fun clear() { _items.postValue(emptyList()) }

    fun totalCount(): Int = _items.value?.sumOf { it.qty } ?: 0
    fun totalPrice(): Long = _items.value?.sumOf { it.qty * it.price } ?: 0L
}
