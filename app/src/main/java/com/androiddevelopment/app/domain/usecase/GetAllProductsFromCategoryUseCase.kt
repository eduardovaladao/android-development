package com.androiddevelopment.app.domain.usecase

import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.repository.ProductRepository
import javax.inject.Inject

class GetAllProductsFromCategoryUseCase @Inject constructor (
    private val repo: ProductRepository
) {
    suspend operator fun invoke(
        categoryId: Int
    ): List<Product>? {
        return repo.getAllProductsFromCategory(categoryId)
    }
}