package com.androiddevelopment.app.data.repository

import com.androiddevelopment.app.data.dto.CategoryDto
import com.androiddevelopment.app.data.dto.ProductDto
import com.androiddevelopment.app.data.mapper.toDomain
import com.androiddevelopment.app.domain.model.Category
import com.androiddevelopment.app.domain.repository.CatalogRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseCatalogRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : CatalogRepository {

    override suspend fun getCategories(): Result<List<Category>> = try {
        val categorySnapshot = firestore.collection("categories").get().await()

        val categories = coroutineScope {
            categorySnapshot.documents.map { catDoc ->
                async {
                    val categoryDto = catDoc.toObject(CategoryDto::class.java)
                        ?: throw Exception("Erro ao ler categoria")

                    // ID correto da categoria
                    val categoryComId = categoryDto.copy(id = catDoc.id)

                    // Busca os produtos
                    val productDtos = catDoc.reference
                        .collection("products")
                        .get()
                        .await()
                        .documents
                        .mapNotNull { prodDoc ->
                            prodDoc.toObject(ProductDto::class.java)?.copy(id = prodDoc.id)
                        }

                    categoryComId.toDomain(productDtos)
                }
            }.awaitAll()
        }

        Result.success(categories)
    } catch (e: Exception) {
        Result.failure(e)
    }
}