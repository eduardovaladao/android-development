package com.androiddevelopment.app.presentation.ui.screens.evaluation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.androiddevelopment.app.presentation.ui.catalog.CatalogProduct
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import kotlin.math.abs
import kotlin.math.roundToInt

internal data class EvaluationCriterion(val name: String, val unit: String) {
    val label get() = if (unit.isBlank()) name else "$name ($unit)"
}

internal data class RankedProduct(
    val name: String,
    val coefficient: Double?,
    val distancePlus: Double?,
    val distanceMinus: Double?,
)

internal sealed interface ProcessingState {
    data object Idle : ProcessingState
    data object Loading : ProcessingState
    data class Error(val message: String) : ProcessingState
}

internal fun validConsistency(rc: Double?) = rc != null && rc.isFinite() && rc in 0.0..0.10
internal fun parseEvaluation(value: String): Double? =
    value.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }

internal fun criterionPairs(criteria: List<EvaluationCriterion>) =
    criteria.flatMapIndexed { i, first -> criteria.drop(i + 1).map { second -> first to second } }

@Composable
internal fun CriteriaScreen(
    criteria: List<EvaluationCriterion>,
    judgments: List<Int>,
    rc: Double?,
    demo: Boolean,
    onJudgment: (Int, Int) -> Unit,
    onValidate: ((List<Int>) -> Unit)?,
    onDemoConsistency: ((Double) -> Unit)?,
    onDemoEqual: (() -> Unit)?,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val pairs = criterionPairs(criteria)
    val answered = pairs.indices.count { judgments.getOrElse(it) { 0 } != 0 }
    val complete = pairs.isNotEmpty() && answered == pairs.size
    var selectedIndex by rememberSaveable(criteria.size) { mutableIntStateOf(0) }
    EvaluationContent("Importância dos critérios", onBack) {
        if (demo) Text("Demonstração · RC de exemplo, sem executar o AHP.")
        Text("Escolha o critério mais importante e a intensidade. 1 significa igual importância. 9 é a intensidade máxima.")
        if (onDemoEqual != null) OutlinedButton(onClick = onDemoEqual) { Text("Preencher pares de exemplo") }
        if (pairs.isEmpty()) Text("Não há pares de critérios para comparar.")
        else {
            val index = selectedIndex.coerceIn(pairs.indices)
            val (first, second) = pairs[index]
            val selection = judgments.getOrElse(index) { 0 }
            Text("Par ${index + 1} de ${pairs.size} · $answered respondidos",
                style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(progress = { answered.toFloat() / pairs.size }, modifier = Modifier.fillMaxWidth())
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(first.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        Text(second.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                    Slider(
                        value = if (selection < 0) (selection + 1).toFloat() else (selection - 1).coerceAtLeast(0).toFloat(),
                        onValueChange = { value ->
                            val step = value.roundToInt()
                            onJudgment(index, if (step < 0) step - 1 else step + 1)
                        },
                        valueRange = -8f..8f,
                        steps = 15,
                    )
                    Text(
                        when {
                            selection == 0 -> "Escolha uma intensidade."
                            selection == 1 -> "Igual importância · 1"
                            selection < 0 -> "${first.name} · ${abs(selection)}"
                            else -> "${second.name} · $selection"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    TextButton(onClick = { onJudgment(index, 1) }) { Text("Igual · 1") }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { selectedIndex = index - 1 }, enabled = index > 0,
                    modifier = Modifier.weight(1f)) { Text("Par anterior") }
                OutlinedButton(onClick = { selectedIndex = index + 1 }, enabled = index < pairs.lastIndex,
                    modifier = Modifier.weight(1f)) { Text("Próximo par") }
            }
        }
        if (onValidate != null) Button(onClick = { onValidate(judgments) }, enabled = complete) {
            Text("Verificar consistência")
        }
        if (onDemoConsistency != null) {
            OutlinedButton(onClick = { onDemoConsistency(0.15) }, enabled = complete) { Text("Carregar exemplo de RC inválida") }
            OutlinedButton(onClick = { onDemoConsistency(0.05) }, enabled = complete) { Text("Carregar exemplo de RC válida") }
        }
        val status = when {
            rc == null || !rc.isFinite() || rc < 0 -> "RC indisponível."
            rc > 0.10 -> "RC $rc acima de 0,10. Reveja as escolhas."
            else -> "RC $rc dentro do limite de 0,10."
        }
        Text(status, color = if (validConsistency(rc)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        Button(onClick = onContinue, enabled = complete && validConsistency(rc)) { Text("Informar valores") }
    }
}

@Composable
internal fun ValuesScreen(
    products: List<CatalogProduct>,
    criteria: List<EvaluationCriterion>,
    values: List<String>,
    onValue: (Int, String) -> Unit,
    onFillDemo: (() -> Unit)?,
    onReview: () -> Unit,
    onBack: () -> Unit,
) {
    val count = products.size * criteria.size
    val ready = count > 0 && values.size == count && values.all { parseEvaluation(it) != null }
    EvaluationContent("Valores dos produtos", onBack) {
        Text("Preencha todos os critérios. Use números não negativos.")
        if (onFillDemo != null) OutlinedButton(onClick = onFillDemo) { Text("Preencher valores de exemplo") }
        if (count == 0) Text("Não há produtos ou critérios para avaliar.")
        products.forEachIndexed { productIndex, product ->
            Text(product.name, style = MaterialTheme.typography.titleLarge)
            criteria.forEachIndexed { criterionIndex, criterion ->
                val index = productIndex * criteria.size + criterionIndex
                val value = values.getOrElse(index) { "" }
                val invalid = value.isNotBlank() && parseEvaluation(value) == null
                OutlinedTextField(
                    value = value, onValueChange = { onValue(index, it) },
                    modifier = Modifier.fillMaxWidth(), label = { Text(criterion.label) },
                    isError = invalid, singleLine = true,
                    supportingText = if (invalid) ({ Text("Informe um número não negativo.") }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        }
        Button(onClick = onReview, enabled = ready) { Text("Revisar matriz") }
    }
}

@Composable
internal fun ReviewScreen(
    products: List<CatalogProduct>,
    criteria: List<EvaluationCriterion>,
    values: List<String>,
    rc: Double?,
    judgments: List<Int>,
    state: ProcessingState,
    onProcess: ((List<Double>) -> Unit)?,
    onDemoRanking: (() -> Unit)?,
    onEditCriteria: () -> Unit,
    onBack: () -> Unit,
) {
    val numbers = values.mapNotNull(::parseEvaluation)
    val ready = validConsistency(rc) && numbers.isNotEmpty() && numbers.size == products.size * criteria.size
    var showJudgments by rememberSaveable { mutableStateOf(false) }
    EvaluationContent("Revisão da avaliação", onBack) {
        Text("RC: ${rc ?: "indisponível"}")
        OutlinedButton(onClick = onEditCriteria) { Text("Rever critérios") }
        TextButton(onClick = { showJudgments = !showJudgments }) {
            Text(if (showJudgments) "Ocultar escolhas dos pares" else "Mostrar escolhas dos pares")
        }
        if (showJudgments) {
            criterionPairs(criteria).zip(judgments).forEach { (pair, value) ->
                val (first, second) = pair
                val choice = when {
                    value == 1 -> "igual (1)"
                    value < 0 -> "${first.name} (${abs(value)})"
                    else -> "${second.name} ($value)"
                }
                Text("${first.name} × ${second.name} · $choice")
            }
        }
        Text("Matriz de decisão", style = MaterialTheme.typography.titleLarge)
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.horizontalScroll(rememberScrollState())) {
                MatrixRow("Produto", criteria.map { it.label }, header = true)
                products.forEachIndexed { index, product ->
                    HorizontalDivider()
                    MatrixRow(product.name, criteria.indices.map { values.getOrNull(index * criteria.size + it).orEmpty() })
                }
            }
        }
        when (state) {
            ProcessingState.Idle -> Unit
            ProcessingState.Loading -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Processando avaliação…")
            }
            is ProcessingState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        }
        if (onProcess == null) Text("Processamento TOPSIS ainda indisponível.")
        Button(
            onClick = { onProcess?.invoke(numbers) },
            enabled = ready && state != ProcessingState.Loading && onProcess != null,
        ) { Text("Confirmar processamento") }
        if (onDemoRanking != null) OutlinedButton(onClick = onDemoRanking, enabled = ready) {
            Text("Abrir ranking de exemplo")
        }
    }
}

@Composable
private fun MatrixRow(title: String, cells: List<String>, header: Boolean = false) {
    Surface(
        color = if (header) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (header) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, Modifier.width(136.dp), style = MaterialTheme.typography.titleSmall)
            cells.forEach { Text(it, Modifier.width(112.dp), style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
internal fun RankingScreen(
    ranking: List<RankedProduct>,
    demo: Boolean,
    onExport: (() -> Unit)?,
    onNewEvaluation: () -> Unit,
    onBack: () -> Unit,
) {
    val maxDistance = ranking.flatMap { listOfNotNull(it.distancePlus, it.distanceMinus) }
        .filter { it.isFinite() && it >= 0.0 }.maxOrNull() ?: 0.0
    EvaluationContent("Resultado da avaliação", onBack) {
        if (demo) Text("Ranking de demonstração. Os números são exemplos e não correspondem aos valores digitados.")
        if (ranking.isEmpty()) Text("Nenhum resultado disponível.")
        ranking.forEachIndexed { index, result ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (index == 0) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                    contentColor = if (index == 0) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary) {
                            Text("${index + 1}º", Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.titleMedium)
                        }
                        Text(result.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    }
                    result.coefficient?.let { Text("Coeficiente de proximidade: $it") }
                    Distance("D+", result.distancePlus, maxDistance)
                    Distance("D−", result.distanceMinus, maxDistance)
                }
            }
        }
        OutlinedButton(onClick = { onExport?.invoke() }, enabled = onExport != null && ranking.isNotEmpty()) {
            Text("Exportar resultado")
        }
        if (onExport == null) Text("Exportação indisponível.")
        Button(onClick = onNewEvaluation, modifier = Modifier.fillMaxWidth()) { Text("Nova avaliação") }
    }
}

@Composable
private fun EvaluationContent(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ScreenContent(title, onBack, highlightTitle = true, content = content)
}

@Composable
private fun Distance(label: String, value: Double?, max: Double) {
    if (value == null || !value.isFinite() || value < 0.0) return
    Text("$label: $value")
    LinearProgressIndicator(
        progress = { if (max > 0) (value / max).toFloat() else 0f },
        modifier = Modifier.fillMaxWidth(),
    )
}
