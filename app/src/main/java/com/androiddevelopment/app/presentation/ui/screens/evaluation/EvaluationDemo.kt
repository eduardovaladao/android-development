package com.androiddevelopment.app.presentation.ui.screens.evaluation

import com.androiddevelopment.app.presentation.ui.catalog.CatalogProduct

internal fun demoCriteria(categoryId: Int): List<EvaluationCriterion> = listOf(
    EvaluationCriterion("Preço", "R$"),
    EvaluationCriterion("Autonomia", "h"),
    EvaluationCriterion("Armazenamento", "GB"),
    EvaluationCriterion("RAM", "GB"),
    if (categoryId == 1) EvaluationCriterion("Câmera", "MP") else EvaluationCriterion("Massa", "kg"),
)

// Valores fixos para demonstrar a apresentação, sem relação com as entradas da avaliação.
internal fun demoRanking(products: List<CatalogProduct>): List<RankedProduct> {
    val scores = listOf(Triple(0.80, 0.05, 0.20), Triple(0.60, 0.10, 0.15), Triple(0.25, 0.15, 0.05))
    return products.reversed().zip(scores) { product, (score, plus, minus) ->
        RankedProduct(product.name, score, plus, minus)
    }
}
