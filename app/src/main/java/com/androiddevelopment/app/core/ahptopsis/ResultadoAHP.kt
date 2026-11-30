package com.androiddevelopment.app.core.ahptopsis

data class ResultadoAHP(
    val pesos: DoubleArray,
    val lambdaMax: Double,
    val ci: Double,
    val ri: Double,
    val rc: Double,
    val consistente: Boolean
)