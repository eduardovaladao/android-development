package com.androiddevelopment.app.data.mapper

import com.androiddevelopment.app.data.dto.CategoryDto
import com.androiddevelopment.app.data.dto.CriterionDto
import com.androiddevelopment.app.data.dto.ProductDto
import com.androiddevelopment.app.domain.model.Category
import com.androiddevelopment.app.domain.model.Criterion
import com.androiddevelopment.app.domain.model.Product

fun CriterionDto.toDomain(): Criterion = Criterion(
    id = this.id,
    name = this.name,
    unit = this.unit,
    description = this.description,
    type = this.type
)

fun CategoryDto.toDomain(products: List<ProductDto>): Category = Category(
    id = this.id,
    name = this.name,
    description = this.description,
    criteria = this.criteria.map { it.toDomain() },
    products = products.map { it.toDomain() }
)

fun ProductDto.toDomain(): Product = Product(
    id = this.id,
    name = this.name,
    manufacturer = this.manufacturer,
    model = this.model,
    evaluations = emptyMap()
)