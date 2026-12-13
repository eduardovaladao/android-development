
package com.androiddevelopment.app.core.ahptopsis

import com.androiddevelopment.app.domain.model.VisitorUser
import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.model.Criterion
import com.androiddevelopment.app.domain.model.TipoCriterio
import com.androiddevelopment.app.domain.model.DecisionResult
import javax.inject.Inject
import kotlin.math.sqrt
import kotlin.math.pow
import kotlin.math.abs

class TopsisEngine @Inject constructor() {

    fun calcularRanking(
        produtos: List<Product>,
        criterios: List<Criterion>,
        pesos: DoubleArray,
        visitorUser: VisitorUser
    ): List<DecisionResult> {

        require(produtos.isNotEmpty()) {
            "A lista de produtos está vazia."
        }

        require(criterios.isNotEmpty()) {
            "A lista de critérios está vazia."
        }

        require(pesos.size == criterios.size) {
            "Quantidade de pesos incompatível."
        }

        require(
            pesos.all { it.isFinite() && it >= 0.0 } &&
                    abs(pesos.sum() - 1.0) < 1e-6
        ) {
            "Os pesos devem ser válidos e somar 1."
        }

        // Montagem da matriz de decisão
        val matriz = Array(produtos.size) { i ->
            DoubleArray(criterios.size) { j ->

                val valor = produtos[i]
                    .evaluations[criterios[j].id.toString()]

                require(valor != null && valor.isFinite()) {
                    "Avaliação inválida ou não encontrada."
                }

                valor
            }
        }

        // Normalização vetorial
        val normalizada = normalizarMatriz(matriz)

        // Ponderação dos critérios
        val ponderada = Array(produtos.size) { i ->
            DoubleArray(criterios.size) { j ->
                normalizada[i][j] * pesos[j]
            }
        }

        // Determinação das soluções ideais
        val (idealPositiva, idealNegativa) =
            determinarIdeais(ponderada, criterios)

        // Cálculo das distâncias
        val distanciaPositiva =
            calcularDistancias(ponderada, idealPositiva)

        val distanciaNegativa =
            calcularDistancias(ponderada, idealNegativa)

        // Coeficiente de proximidade relativa
        val resultados = produtos.mapIndexed { i, produto ->

            val dPositiva = distanciaPositiva[i]
            val dNegativa = distanciaNegativa[i]

            val soma = dPositiva + dNegativa

            val coeficiente = if (soma == 0.0) {
                0.0
            } else {
                dNegativa / soma
            }

            DecisionResult(
                id = 0,
                visitorUser = visitorUser,
                product = produto,
                distanceToIdeal = dPositiva,
                distanceToAntiIdeal = dNegativa,
                closenessCoefficient = coeficiente,
                rankPosition = 0
            )
        }

        // Ordenação decrescente e definição das posições
        return resultados
            .sortedByDescending { it.closenessCoefficient }
            .mapIndexed { index, resultado ->
                resultado.copy(rankPosition = index + 1)
            }
    }

    private fun normalizarMatriz(
        matriz: Array<DoubleArray>
    ): Array<DoubleArray> {

        val m = matriz.size
        val n = matriz[0].size

        val normas = DoubleArray(n) { j ->
            sqrt(
                (0 until m).sumOf { i ->
                    matriz[i][j].pow(2)
                }
            )
        }

        return Array(m) { i ->
            DoubleArray(n) { j ->

                if (normas[j] == 0.0) {
                    0.0
                } else {
                    matriz[i][j] / normas[j]
                }
            }
        }
    }

    private fun determinarIdeais(
        matriz: Array<DoubleArray>,
        criterios: List<Criterion>
    ): Pair<DoubleArray, DoubleArray> {

        val n = criterios.size

        val idealPositiva = DoubleArray(n)
        val idealNegativa = DoubleArray(n)

        for (j in 0 until n) {

            val coluna = matriz.map { it[j] }

            val maior = coluna.maxOrNull()!!
            val menor = coluna.minOrNull()!!
            val isBenefit = criterios[j].type.equals("BENEFIT", ignoreCase = true)

            if (isBenefit) {

                idealPositiva[j] = maior
                idealNegativa[j] = menor

            } else {

                idealPositiva[j] = menor
                idealNegativa[j] = maior
            }
        }

        return Pair(idealPositiva, idealNegativa)
    }

    private fun calcularDistancias(
        matriz: Array<DoubleArray>,
        ideal: DoubleArray
    ): DoubleArray {

        return DoubleArray(matriz.size) { i ->

            sqrt(
                ideal.indices.sumOf { j ->
                    (matriz[i][j] - ideal[j]).pow(2)
                }
            )
        }
    }
}
