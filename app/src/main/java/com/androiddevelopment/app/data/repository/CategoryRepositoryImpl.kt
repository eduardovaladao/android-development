package com.androiddevelopment.app.data.repository

import com.androiddevelopment.app.data.local.dao.CategoryDao
import com.androiddevelopment.app.domain.model.Category
import com.androiddevelopment.app.domain.repository.CategoryRepository
import javax.inject.Inject

class CategoryRepositoryImpl
@Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {
    override suspend fun getAllCategories(): List<Category> {
        val entities = dao.getAllCategories()
        return entities.map { entity ->
            Category(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                criteria = emptyList(),
                products = emptyList()
            )
        }
    }
}