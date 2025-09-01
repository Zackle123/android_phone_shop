package com.filip.phoneshop.ui.product

import androidx.lifecycle.*
import com.filip.phoneshop.data.models.Product
import com.filip.phoneshop.data.repositories.ProductRepository
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val repo: ProductRepository,
    private val productId: String
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _product = MutableLiveData<Product?>(null)
    val product: LiveData<Product?> = _product

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun load() {
        if (_loading.value == true) return
        _loading.value = true
        viewModelScope.launch {
            val res = repo.getProduct(productId)
            res.onSuccess { _product.postValue(it) }
                .onFailure { _error.postValue(it.message ?: "Failed to load product") }
            _loading.postValue(false)
        }
    }
}

class ProductDetailViewModelFactory(
    private val repo: ProductRepository,
    private val productId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductDetailViewModel(repo, productId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
