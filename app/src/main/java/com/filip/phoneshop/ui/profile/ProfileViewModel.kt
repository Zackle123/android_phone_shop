package com.filip.phoneshop.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.filip.phoneshop.data.models.User
import com.filip.phoneshop.data.repositories.AuthRepository

class ProfileViewModel(
    private val repo: AuthRepository
) : ViewModel() {

    private val _user = MutableLiveData<User?>(repo.currentUser())
    val user: LiveData<User?> = _user

    fun logout() = repo.logout()

    override fun onCleared() { super.onCleared() }
}