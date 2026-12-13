package com.androiddevelopment.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androiddevelopment.app.core.ahptopsis.AhpEngine
import com.androiddevelopment.app.core.ahptopsis.TopsisEngine
import com.androiddevelopment.app.domain.model.Criterion
import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.model.VisitorUser
import com.androiddevelopment.app.presentation.ui.screens.evaluation.ProcessingState
import com.androiddevelopment.app.presentation.ui.screens.evaluation.RankedProduct
import com.androiddevelopment.app.presentation.ui.screens.evaluation.parseEvaluation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs
import com.androiddevelopment.app.core.*

@HiltViewModel
class EvaluationViewModel @Inject constructor(
    private val ahpEngine: AhpEngine,
    private val topsisEngine: TopsisEngine,
) : ViewModel() {
    private val _judgments = MutableStateFlow<List<Int>>(emptyList())
    val judgments: StateFlow<List<Int>> = _judgments.asStateFlow()

    private val _values = MutableStateFlow<List<String>>(emptyList())
    val values: StateFlow<List<String>> = _values.asStateFlow()

    private val _rc = MutableStateFlow<Double?>(null)
    val rc: StateFlow<Double?> = _rc.asStateFlow()

    private val _ranking = MutableStateFlow<List<RankedProduct>>(emptyList())
    val ranking: StateFlow<List<RankedProduct>> = _ranking.asStateFlow()

    private val _processingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState: StateFlow<ProcessingState> = _processingState.asStateFlow()

    fun initEvaluation(numPairs: Int, numCells: Int) {
        // inicializar valores antes de calcular
        if (_judgments.value.size != numPairs) {
            _judgments.value = List(numPairs) { 0 }
        }
        if (_values.value.size != numCells) {
            _values.value = List(numCells) { "" }
        }
    }

    fun updateJudgment(index: Int, value: Int) {
        // atualiza os judgments
        val current = _judgments.value.toMutableList()
        if (index in current.indices) {
            current[index] = value
            _judgments.value = current
            _rc.value = null
        }

    }

    fun updateValue(index: Int, value: String) {
        // atualiza o valor dado a celula de texto
        val current = _values.value.toMutableList()
        if (index in current.indices) {
            current[index] = value
            _values.value = current
        }
    }

    fun setDemoRc(value: Double) {
        _rc.value = value
    }

    fun fillDemoEqualJudgments(numPairs: Int) {
        _judgments.value = List(numPairs) { 1 }
        _rc.value = null
    }

    fun fillDemoValues(numCells: Int) {
        _values.value = List(numCells) { (it + 1).toString() }
    }

    fun setDemoRanking(products: List<Product>) {
        _ranking.value = products.mapIndexed { index, product ->
            RankedProduct(
                name = product.name,
                coefficient = 0.85 - index * 0.1,
                distancePlus = 0.1 + index * 0.05,
                distanceMinus = 0.5 - index * 0.05
            )
        }
    }
    // AHP Engine
    fun validateAhpConsistency(numCriteria: Int) {
        val matrix = montarMatriz(numCriteria, _judgments.value)
        val result = ahpEngine.calcularPesos(matrix)
        _rc.value = result.rc
    }

    // TOPSIS Engine
    fun calculateTopsis(
        products: List<Product>,
        criteria: List<Criterion>,
        visitorName: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _processingState.value = ProcessingState.Loading
            try {
                val matrizAhp = montarMatriz(criteria.size, _judgments.value)
                val ahpResult = ahpEngine.calcularPesos(matrizAhp)

                val evaluatedProducts = products.mapIndexed { pindex, product ->
                    val mapaDeAvaliacoes = criteria.mapIndexed { cindex, criterion ->
                        val valStr =
                            _values.value.getOrNull(pindex * criteria.size + cindex).orEmpty()
                        val valDouble = parseEvaluation(valStr) ?: 0.0
                        criterion.id.toString() to valDouble
                    }.toMap()
                    product.copy(evaluations = mapaDeAvaliacoes)
                }

                val visitor = VisitorUser(id = 1, nickname = visitorName ?: "Visitante")
                val topsisResults = topsisEngine.calcularRanking(
                    produtos = evaluatedProducts,
                    criterios = criteria,
                    pesos = ahpResult.pesos,
                    visitorUser = visitor
                )

                _ranking.value = topsisResults.map { res ->
                    RankedProduct(
                        name = res.product.name,
                        coefficient = res.closenessCoefficient,
                        distancePlus = res.distanceToIdeal,
                        distanceMinus = res.distanceToAntiIdeal
                    )
                }

                _processingState.value = ProcessingState.Idle
                onSuccess()
            } catch(e: Exception) {
                _processingState.value = ProcessingState.Error(e.message ?: "Erro ao calcular o ranking.")
            }
        }
    }

    fun reset() {
        _judgments.value = emptyList()
        _values.value = emptyList()
        _rc.value = null
        _ranking.value = emptyList()
        _processingState.value = ProcessingState.Idle
    }

    private fun montarMatriz(numCriterios: Int, judgments: List<Int>): Array<DoubleArray> {
        val matriz = Array(numCriterios) { DoubleArray(numCriterios) { 1.0 } }
        var index = 0
        for (i in 0 until numCriterios) {
            for (j in i + 1 until numCriterios) {
                val selection = judgments.getOrElse(index) { 1 }

                val ratio = when {
                    selection == 0 || selection == 1 -> 1.0
                    selection < 0 -> abs(selection).toDouble()
                    else -> 1.0 / selection.toDouble()

                }
                matriz[i][j] = ratio
                matriz[j][i] = 1.0 / ratio
                index++
            }
        }
        return matriz
    }



}