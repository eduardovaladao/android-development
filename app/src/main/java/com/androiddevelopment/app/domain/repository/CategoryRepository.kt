package com.androiddevelopment.app.domain.repository

import com.androiddevelopment.app.domain.model.Category

interface CategoryRepository {
    suspend fun getAllCategories(): List<Category>
}
