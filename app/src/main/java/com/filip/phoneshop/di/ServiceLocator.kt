package com.filip.phoneshop.di

import com.filip.phoneshop.data.remote.FirestoreDataSource
import com.filip.phoneshop.data.repositories.AuthRepository
import com.filip.phoneshop.data.repositories.AuthRepositoryImpl
import com.filip.phoneshop.data.repositories.ProductRepository
import com.filip.phoneshop.data.repositories.ProductRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object ServiceLocator {
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    private val fsDataSource by lazy { FirestoreDataSource(db) }

    val productRepository: ProductRepository by lazy { ProductRepositoryImpl(fsDataSource) }

    val authRepository: AuthRepository by lazy { AuthRepositoryImpl(auth, fsDataSource) }
}
