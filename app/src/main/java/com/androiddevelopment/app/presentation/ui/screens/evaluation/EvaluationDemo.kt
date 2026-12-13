package com.androiddevelopment.app.presentation.ui.screens.evaluation

import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.model.Criterion // 👈 Import adicionado

internal fun demoCriteria(categoryId: String): List<Criterion> = listOf(
    // Como o modelo do Firebase pede id, name, unit, description e type, preenchemos os campos:
    Criterion(id = "1", name = "Preço", unit = "R$", description = "", type = "COST"),
    Criterion(id = "2", name = "Autonomia", unit = "h", description = "", type = "BENEFIT"),
    Criterion(id = "3", name = "Armazenamento", unit = "GB", description = "", type = "BENEFIT"),
    Criterion(id = "4", name = "RAM", unit = "GB", description = "", type = "BENEFIT"),
    if (categoryId == "1") Criterion(id = "5", name = "Câmera", unit = "MP", description = "", type = "BENEFIT")
    else Criterion(id = "5", name = "Massa", unit = "kg", description = "", type = "COST"),
)

internal fun demoRanking(products: List<Product>): List<RankedProduct> {
    val scores = listOf(Triple(0.80, 0.05, 0.20), Triple(0.60, 0.10, 0.15), Triple(0.25, 0.15, 0.05))
    return products.reversed().zip(scores) { product, (score, plus, minus) ->
        RankedProduct(product.name, score, plus, minus)
    }
}