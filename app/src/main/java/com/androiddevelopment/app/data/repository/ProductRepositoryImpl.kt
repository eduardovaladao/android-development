package com.androiddevelopment.app.data.repository

import com.androiddevelopment.app.data.local.dao.ProductDao
import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl
@Inject constructor(
    private val dao: ProductDao
) : ProductRepository {
    override suspend fun getById(id: Int): Product? {
        val entity = dao.getById(id)
        return entity?.let {
            Product(
                id = it.id,
                name = it.name,
                manufacturer = it.manufacturer,
                model = it.model
            )
        }
    }

    override suspend fun getAllProductsFromCategory(categoryId: Int): List<Product> {
        val entities = dao.getAllProductsFromCategory(categoryId)
        return entities.map {
            Product(
                id = it.id,
                name = it.name,
                manufacturer = it.manufacturer,
                model = it.model
            )
        }
    }
}