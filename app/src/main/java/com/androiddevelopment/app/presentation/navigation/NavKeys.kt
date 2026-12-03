package com.androiddevelopment.app.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


@Serializable
data object LoginKey : NavKey

@Serializable
data object HomeKey : NavKey

@Serializable
data class ProductListKey(val categoryId: Int) : NavKey

@Serializable
data class ProductDetailKey(val categoryId: Int, val productId: Int) : NavKey