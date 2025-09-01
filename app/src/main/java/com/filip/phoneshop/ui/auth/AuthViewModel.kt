package com.filip.phoneshop.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.filip.phoneshop.data.models.User
import com.filip.phoneshop.data.repositories.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repo: AuthRepository
) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _authUser = MutableLiveData<User?>(null)
    val authUser: LiveData<User?> = _authUser

    fun login(email: String, password: String) {
        _loading.value = true
        viewModelScope.launch {
            val res = repo.login(email, password)
            _loading.postValue(false)
            res.onSuccess { _authUser.postValue(it) }
                .onFailure { _error.postValue(it.message ?: "Login failed") }
        }
    }

    // ✅ two arguments only
    fun register(email: String, password: String) {
        _loading.value = true
        viewModelScope.launch {
            val res = repo.register(email, password)
            _loading.postValue(false)
            res.onSuccess { _authUser.postValue(it) }
                .onFailure { _error.postValue(it.message ?: "Register failed") }
        }
    }

    fun logout() = repo.logout()
}
