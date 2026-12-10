package com.androiddevelopment.app.domain.model

data class Category (
    val id: String,
    val name: String,
    val description: String,
    val criteria: List<Criterion>,
    val products: List<Product>
)