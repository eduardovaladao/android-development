package com.androiddevelopment.app.domain.repository

import com.androiddevelopment.app.domain.model.Category

interface CatalogRepository {
    suspend fun getCategories(): Result<List<Category>>
}