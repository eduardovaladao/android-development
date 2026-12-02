package com.androiddevelopment.app.domain.usecase

import com.androiddevelopment.app.domain.model.Category
import com.androiddevelopment.app.domain.repository.CategoryRepository
import javax.inject.Inject

class GetAllCategoriesUseCase @Inject constructor(
    private val repo: CategoryRepository
) {
    suspend operator fun invoke(): List<Category>? {
        return repo.getAllCategories()
    }
}