package com.androiddevelopment.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.androiddevelopment.app.data.local.entity.ProductEntity

@Dao
interface ProductDao {
    @Insert
    suspend fun insert(productEntity: ProductEntity)

    @Update
    suspend fun update(productEntity: ProductEntity)

    @Delete
    suspend fun delete(productEntity: ProductEntity)

    @Query("SELECT * FROM product WHERE id = :id")
    suspend fun getById(id: Int): ProductEntity?

    @Query("SELECT * FROM product WHERE id_category = :categoryId")
    suspend fun getAllProductsFromCategory(categoryId: Int): List<ProductEntity>
}
