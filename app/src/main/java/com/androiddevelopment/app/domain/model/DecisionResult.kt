package com.androiddevelopment.app.domain.model

data class DecisionResult(
    val id: Int,
    val visitorUser: VisitorUser,
    val product: Product,
    val distanceToIdeal: Double,
    val distanceToAntiIdeal: Double,
    val closenessCoefficient: Double,
    val rankPosition: Int,
)
