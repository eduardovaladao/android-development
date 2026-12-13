
package com.androiddevelopment.app.core.ahptopsis

import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.pow

class AhpEngine @Inject constructor() {

    // Tabela de índices aleatórios de Saaty
    private val tabelaRI = mapOf(
        1 to 0.0,
        2 to 0.0,
        3 to 0.58,
        4 to 0.90,
        5 to 1.12,
        6 to 1.24,
        7 to 1.32,
        8 to 1.41,
        9 to 1.45,
        10 to 1.49
    )

    fun calcularPesos(
        matriz: Array<DoubleArray>
    ): ResultadoAHP {

        val n = matriz.size

        require(n in 1..10) {
            "A matriz deve possuir entre 1 e 10 critérios."
        }

        require(validarReciprocidade(matriz)) {
            "A matriz de comparação é inválida."
        }

        // Calcula a média geométrica de cada linha
        val mediasGeometricas = DoubleArray(n) { i ->
            var produto = 1.0

            for (j in 0 until n) {
                produto *= matriz[i][j]
            }

            produto.pow(1.0 / n)
        }

        // Normaliza as médias para obter os pesos
        val somaMedias = mediasGeometricas.sum()

        val pesos = DoubleArray(n) { i ->
            mediasGeometricas[i] / somaMedias
        }

        return calcularConsistencia(matriz, pesos)
    }

    fun calcularConsistencia(
        matriz: Array<DoubleArray>,
        pesos: DoubleArray
    ): ResultadoAHP {

        val n = matriz.size

        require(n in 1..10)
        require(validarReciprocidade(matriz))

        require(
            pesos.size == n &&
                    pesos.all { it.isFinite() && it > 0.0 } &&
                    abs(pesos.sum() - 1.0) < 1e-6
        ) {
            "O vetor de pesos é inválido."
        }

        // Multiplicação da matriz pelo vetor de pesos
        val aw = DoubleArray(n) { i ->
            (0 until n).sumOf { j ->
                matriz[i][j] * pesos[j]
            }
        }

        // Calcula lambda máximo aproximado
        val lambdaMax = (0 until n).sumOf { i ->
            aw[i] / pesos[i]
        } / n

        // Índice de consistência
        val ci = if (n > 1) {
            ((lambdaMax - n) / (n - 1))
                .coerceAtLeast(0.0)
        } else {
            0.0
        }

        // Índice aleatório
        val ri = tabelaRI.getValue(n)

        // Razão de consistência
        val rc = if (ri == 0.0) {
            0.0
        } else {
            ci / ri
        }

        return ResultadoAHP(
            pesos = pesos,
            lambdaMax = lambdaMax,
            ci = ci,
            ri = ri,
            rc = rc,
            consistente = rc <= 0.10
        )
    }

    private fun validarReciprocidade(
        matriz: Array<DoubleArray>
    ): Boolean {

        val n = matriz.size
        val tolerancia = 1e-6

        if (n == 0 || matriz.any { it.size != n }) {
            return false
        }

        for (i in 0 until n) {

            if (abs(matriz[i][i] - 1.0) > tolerancia) {
                return false
            }

            for (j in 0 until n) {

                val valor = matriz[i][j]

                if (!valor.isFinite() ||
                    valor < 1.0 / 9.0 - tolerancia ||
                    valor > 9.0 + tolerancia
                ) {
                    return false
                }

                if (
                    abs(valor * matriz[j][i] - 1.0) >
                    tolerancia
                ) {
                    return false
                }
            }
        }

        return true
    }
}
