package com.androiddevelopment.app.presentation.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.androiddevelopment.app.presentation.ui.catalog.sampleCategories
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import com.androiddevelopment.app.presentation.ui.screens.evaluation.*
import com.androiddevelopment.app.presentation.ui.screens.home.Appearance
import com.androiddevelopment.app.presentation.ui.screens.home.HomeScreen
import com.androiddevelopment.app.presentation.ui.screens.home.SettingsScreen
import com.androiddevelopment.app.presentation.ui.screens.login.AccountScreen
import com.androiddevelopment.app.presentation.ui.screens.login.EntryScreen
import com.androiddevelopment.app.presentation.ui.screens.products.ProductDetailScreen
import com.androiddevelopment.app.presentation.ui.screens.products.ProductListScreen
import com.androiddevelopment.app.presentation.viewmodel.LoginViewModel
import com.androiddevelopment.app.presentation.viewmodel.VisitorUserUiState
import com.androiddevelopment.app.ui.screens.login.LoginScreen
import com.androiddevelopment.app.ui.theme.AndroidappTheme

@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(EntryKey)
    val visitorState by loginViewModel.uiState.collectAsStateWithLifecycle()
    var visitorName by rememberSaveable { mutableStateOf<String?>(null) }
    var appearance by rememberSaveable { mutableStateOf(Appearance.System) }

    var judgments by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }
    var values by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var demoRc by rememberSaveable { mutableStateOf<Double?>(null) }

    fun push(from: NavKey, to: NavKey) {
        if (backStack.lastOrNull() == from) backStack.add(to)
    }

    fun back(from: NavKey) {
        if (backStack.lastOrNull() == from && backStack.size > 1) backStack.removeLastOrNull()
    }

    fun resetEvaluation() {
        judgments = arrayListOf()
        values = arrayListOf()
        demoRc = null
    }

    val darkTheme = when (appearance) {
        Appearance.System -> isSystemInDarkTheme()
        Appearance.Light -> false
        Appearance.Dark -> true
    }

    AndroidappTheme(darkTheme = darkTheme) {
        Surface(Modifier.fillMaxSize()) {
            NavDisplay(
                backStack = backStack,
                modifier = modifier,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<EntryKey> {
                        EntryScreen(
                            loading = visitorState == VisitorUserUiState.Loading,
                            onVisitor = { push(EntryKey, LoginKey) },
                            onAccount = { push(EntryKey, AccountKey()) },
                        )
                    }
                    entry<AccountKey> { key ->
                        AccountScreen(
                            register = key.register,
                            onBack = { back(key) },
                            onRegister = if (key.register) null else ({ push(key, AccountKey(register = true)) }),
                        )
                    }
                    entry<LoginKey> {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onBack = { back(LoginKey) },
                            onContinue = { nickname ->
                                if (backStack.lastOrNull() == LoginKey) {
                                    visitorName = nickname
                                    backStack.removeLastOrNull()
                                    backStack[0] = HomeKey
                                }
                            },
                        )
                    }
                    entry<HomeKey> {
                        HomeScreen(
                            categories = sampleCategories,
                            demo = true,
                            onSettings = { push(HomeKey, SettingsKey) },
                            onCategoryClick = { push(HomeKey, ProductListKey(it)) },
                        )
                    }
                    entry<SettingsKey> {
                        SettingsScreen(visitorName, appearance, { appearance = it }, { back(SettingsKey) })
                    }
                    entry<ProductListKey> { key ->
                        val category = sampleCategories.find { it.id == key.categoryId }
                        ProductListScreen(
                            category = category,
                            onProductClick = { push(key, ProductDetailKey(key.categoryId, it)) },
                            onBack = { back(key) },
                            onCompare = {
                                if (backStack.lastOrNull() == key && category != null) {
                                    val criteria = demoCriteria(category.id)
                                    resetEvaluation()
                                    judgments = ArrayList(List(criterionPairs(criteria).size) { 0 })
                                    values = ArrayList(List(category.products.size * criteria.size) { "" })
                                    push(key, EvaluationKey(category.id, EvaluationStep.Criteria))
                                }
                            },
                        )
                    }
                    entry<ProductDetailKey> { key ->
                        val product = sampleCategories.find { it.id == key.categoryId }
                            ?.products?.find { it.id == key.productId }
                        ProductDetailScreen(product, onBack = { back(key) })
                    }
                    entry<EvaluationKey> { key ->
                        val category = sampleCategories.find { it.id == key.categoryId }
                        if (category == null) {
                            ScreenContent("Avaliação", { back(key) }) { Text("Categoria não encontrada.") }
                        } else {
                            val criteria = demoCriteria(key.categoryId)
                            val products = category.products
                            val onBack = { back(key) }
                            when (key.step) {
                                EvaluationStep.Criteria -> CriteriaScreen(
                                    criteria = criteria,
                                    judgments = judgments,
                                    rc = demoRc,
                                    demo = true,
                                    onJudgment = { index, value ->
                                        if (judgments[index] != value) {
                                            judgments = ArrayList(judgments).apply { set(index, value) }
                                            demoRc = null
                                        }
                                    },
                                    onValidate = null,
                                    onDemoConsistency = { demoRc = it },
                                    onDemoEqual = {
                                        judgments = ArrayList(List(criterionPairs(criteria).size) { 1 })
                                        demoRc = null
                                    },
                                    onContinue = { push(key, key.copy(step = EvaluationStep.Values)) },
                                    onBack = onBack,
                                )
                                EvaluationStep.Values -> ValuesScreen(
                                    products = products,
                                    criteria = criteria,
                                    values = values,
                                    onValue = { index, value ->
                                        values = ArrayList(values).apply { set(index, value) }
                                    },
                                    onFillDemo = {
                                        values = ArrayList(List(products.size * criteria.size) { (it + 1).toString() })
                                    },
                                    onReview = { push(key, key.copy(step = EvaluationStep.Review)) },
                                    onBack = onBack,
                                )
                                EvaluationStep.Review -> ReviewScreen(
                                    products = products,
                                    criteria = criteria,
                                    values = values,
                                    rc = demoRc,
                                    judgments = judgments,
                                    state = ProcessingState.Idle,
                                    onProcess = null,
                                    onDemoRanking = { push(key, key.copy(step = EvaluationStep.Ranking)) },
                                    onEditCriteria = {
                                        if (backStack.lastOrNull() == key) {
                                            back(key)
                                            back(key.copy(step = EvaluationStep.Values))
                                        }
                                    },
                                    onBack = onBack,
                                )
                                EvaluationStep.Ranking -> RankingScreen(
                                    ranking = demoRanking(products),
                                    demo = true,
                                    onExport = null,
                                    onNewEvaluation = {
                                        if (backStack.lastOrNull() == key) {
                                            while (backStack.lastOrNull() is EvaluationKey) {
                                                backStack.removeLastOrNull()
                                            }
                                            resetEvaluation()
                                        }
                                    },
                                    onBack = onBack,
                                )
                            }
                        }
                    }
                },
            )
        }
    }
}
