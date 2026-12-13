package com.androiddevelopment.app

import com.androiddevelopment.app.core.ahptopsis.AhpEngine
import com.androiddevelopment.app.core.ahptopsis.TopsisEngine
import com.androiddevelopment.app.domain.model.Criterion
import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.model.VisitorUser
import org.junit.Assert.*
import org.junit.Test

class AhpEngineTest {

    private val ahpEngine = AhpEngine()
    private val topsisEngine = TopsisEngine()

    @Test
    fun testAhpEngine_CalculatesWeightsAndConsistencyCorrectly() {
        // Matriz 3x3 consistente de comparação de 3 critérios
        val matrix = arrayOf(
            doubleArrayOf(1.0, 3.0, 5.0),
            doubleArrayOf(1.0 / 3.0, 1.0, 3.0),
            doubleArrayOf(1.0 / 5.0, 1.0 / 3.0, 1.0)
        )

        val result = ahpEngine.calcularPesos(matrix)

        // Valida que os pesos somam 1
        val somaPesos = result.pesos.sum()
        assertEquals(1.0, somaPesos, 1e-4)

        // Valida que a matriz é considerada consistente (RC <= 0.10)
        assertTrue(result.consistente)
        assertTrue(result.rc in 0.0..0.10)
        assertTrue(result.pesos[0] > result.pesos[1])
        assertTrue(result.pesos[1] > result.pesos[2])
    }

    @Test
    fun testTopsisEngine_CalculatesRankingAndClosenessCoefficients() {
        val visitor = VisitorUser(id = 1, nickname = "Visitante Teste")

        val criteria = listOf(
            Criterion(id = "c1", name = "Preço", unit = "R$", description = "Custo", type = "COST"),
            Criterion(id = "c2", name = "Desempenho", unit = "pts", description = "Benefício", type = "BENEFIT")
        )

        val products = listOf(
            Product(id = "p1", name = "Produto A", manufacturer = "Marca X", model = "M1", evaluations = mapOf("c1" to 1000.0, "c2" to 90.0)),
            Product(id = "p2", name = "Produto B", manufacturer = "Marca Y", model = "M2", evaluations = mapOf("c1" to 1500.0, "c2" to 85.0)),
            Product(id = "p3", name = "Produto C", manufacturer = "Marca Z", model = "M3", evaluations = mapOf("c1" to 700.0, "c2" to 70.0))
        )

        val pesos = doubleArrayOf(0.5, 0.5)

        val ranking = topsisEngine.calcularRanking(
            produtos = products,
            criterios = criteria,
            pesos = pesos,
            visitorUser = visitor
        )

        // Valida o número de resultados
        assertEquals(3, ranking.size)

        // Valida que as posições de ranking são de 1 a 3
        assertEquals(1, ranking[0].rankPosition)
        assertEquals(2, ranking[1].rankPosition)
        assertEquals(3, ranking[2].rankPosition)

        // Valida que a lista está ordenada por closenessCoefficient decrescente
        assertTrue(ranking[0].closenessCoefficient >= ranking[1].closenessCoefficient)
        assertTrue(ranking[1].closenessCoefficient >= ranking[2].closenessCoefficient)

        // Valida que a distância até a solução ideal e anti-ideal são maiores que 0
        ranking.forEach { item ->
            assertTrue(item.distanceToIdeal >= 0.0)
            assertTrue(item.distanceToAntiIdeal >= 0.0)
            assertTrue(item.closenessCoefficient in 0.0..1.0)
        }
    }
}
