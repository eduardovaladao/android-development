package com.androiddevelopment.app.domain.repository

import com.androiddevelopment.app.domain.model.Product

interface ProductRepository {
    suspend fun getById(id: Int): Product?
    suspend fun getAllProductsFromCategory(categoryId: Int): List<Product>?
}
