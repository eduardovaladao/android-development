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

@Serializable
data object EntryKey : NavKey

@Serializable
data class AccountKey(val register: Boolean = false) : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
enum class EvaluationStep { Criteria, Values, Review, Ranking }

@Serializable
data class EvaluationKey(val categoryId: Int, val step: EvaluationStep) : NavKey