package com.filip.phoneshop.ui.product

import androidx.lifecycle.*
import com.filip.phoneshop.data.models.Product
import com.filip.phoneshop.data.repositories.ProductRepository
import kotlinx.coroutines.launch

class ProductViewModel(private val repo: ProductRepository) : ViewModel() {
    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading
    private val _products = MutableLiveData<List<Product>>(emptyList())
    val products: LiveData<List<Product>> = _products
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun load(force: Boolean = false) {
        if (_loading.value == true && !force) return
        _loading.value = true
        viewModelScope.launch {
            val res = repo.getProducts()
            res.onSuccess { _products.postValue(it) }
                .onFailure { _error.postValue(it.message ?: "Failed to load products") }
            _loading.postValue(false)
        }
    }

    // NEW: description is saved inside specs["description"]
    fun addProduct(name: String, brand: String, price: Long, imageUrl: String, description: String) {
        _loading.value = true
        viewModelScope.launch {
            val specs = if (description.isNotBlank()) mapOf("description" to description) else emptyMap()
            val res = repo.addProduct(Product(name = name, brand = brand, price = price, imageUrl = imageUrl, specs = specs))
            res.onFailure { _error.postValue(it.message ?: "Add failed") }
            load(force = true)
        }
    }

    // Back-compat overloads (optional)
    fun addProduct(name: String, brand: String, price: Long, imageUrl: String) =
        addProduct(name, brand, price, imageUrl, "")
    fun addProduct(name: String, brand: String, price: Long) =
        addProduct(name, brand, price, "", "")

    fun updateProduct(p: Product) {
        _loading.value = true
        viewModelScope.launch {
            val res = repo.updateProduct(p.id, p)
            res.onFailure { _error.postValue(it.message ?: "Update failed") }
            load(force = true)
        }
    }

    fun deleteProduct(id: String) {
        _loading.value = true
        viewModelScope.launch {
            val res = repo.deleteProduct(id)
            res.onFailure { _error.postValue(it.message ?: "Delete failed") }
            load(force = true)
        }
    }
}
