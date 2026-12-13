package com.androiddevelopment.app.presentation.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import com.androiddevelopment.app.presentation.ui.screens.evaluation.*
import com.androiddevelopment.app.presentation.ui.screens.home.Appearance
import com.androiddevelopment.app.presentation.ui.screens.home.HomeScreen
import com.androiddevelopment.app.presentation.ui.screens.home.SettingsScreen
import com.androiddevelopment.app.presentation.ui.screens.login.AccountScreen
import com.androiddevelopment.app.presentation.ui.screens.login.EntryScreen
import com.androiddevelopment.app.presentation.ui.screens.login.LoginScreen
import com.androiddevelopment.app.presentation.ui.screens.products.ProductDetailScreen
import com.androiddevelopment.app.presentation.ui.screens.products.ProductListScreen
import com.androiddevelopment.app.presentation.viewmodel.AuthUiState
import com.androiddevelopment.app.presentation.viewmodel.CatalogUiState
import com.androiddevelopment.app.presentation.viewmodel.CatalogViewModel
import com.androiddevelopment.app.presentation.viewmodel.EvaluationViewModel
import com.androiddevelopment.app.presentation.viewmodel.LoginViewModel
import com.androiddevelopment.app.ui.theme.AndroidappTheme

@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel,
    catalogViewModel: CatalogViewModel,
    evaluationViewModel: EvaluationViewModel,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(EntryKey)
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val currentUser by loginViewModel.currentUser.collectAsStateWithLifecycle()

    var visitorName by rememberSaveable { mutableStateOf<String?>(null) }
    var appearance by rememberSaveable { mutableStateOf(Appearance.System) }

    val judgments by evaluationViewModel.judgments.collectAsStateWithLifecycle()
    val values by evaluationViewModel.values.collectAsStateWithLifecycle()
    val rc by evaluationViewModel.rc.collectAsStateWithLifecycle()
    val ranking by evaluationViewModel.ranking.collectAsStateWithLifecycle()
    val processingState by evaluationViewModel.processingState.collectAsStateWithLifecycle()

    val catalogState by catalogViewModel.uiState.collectAsStateWithLifecycle()
    val categories = (catalogState as? CatalogUiState.Success)?.categories ?: emptyList()

    fun push(from: NavKey, to: NavKey) {
        if (backStack.lastOrNull() == from) backStack.add(to)
    }

    fun back(from: NavKey) {
        if (backStack.lastOrNull() == from && backStack.size > 1) backStack.removeLastOrNull()
    }

    LaunchedEffect(currentUser) {
        val current = backStack.lastOrNull()
        val inAuthFlow = current is EntryKey || current is AccountKey || current is LoginKey
        when {
            currentUser != null && inAuthFlow -> {
                visitorName = currentUser?.displayName
                while (backStack.size > 1) backStack.removeLastOrNull()
                backStack[0] = HomeKey
            }
            currentUser == null && !inAuthFlow -> {
                visitorName = null
                while (backStack.size > 1) backStack.removeLastOrNull()
                backStack[0] = EntryKey
            }
        }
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
                            loading = uiState is AuthUiState.Loading,
                            onVisitor = { push(EntryKey, LoginKey) },
                            onAccount = { push(EntryKey, AccountKey()) },
                        )
                    }
                    entry<AccountKey> { key ->
                        AccountScreen(
                            register = key.register,
                            onBack = { back(key) },
                            onRegister = if (key.register) null else ({ push(key, AccountKey(register = true)) }),
                            onSubmit = { email, password ->
                                if (key.register) loginViewModel.register(email, password)
                                else loginViewModel.login(email, password)
                            },
                            loading = uiState is AuthUiState.Loading,
                            error = (uiState as? AuthUiState.Error)?.message,
                        )
                    }
                    entry<LoginKey> {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onBack = { back(LoginKey) },
                            onContinue = { /* guard cuida da navegação */ },
                        )
                    }
                    entry<HomeKey> {
                        when (val state = catalogState) {
                            is CatalogUiState.Loading -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                            is CatalogUiState.Error -> {
                                ScreenContent("Erro", {}) {
                                    Text(state.message)
                                    Button(onClick = { catalogViewModel.loadCategories() }) {
                                        Text("Tentar novamente")
                                    }
                                }
                            }
                            is CatalogUiState.Success -> {
                                HomeScreen(
                                    categories = state.categories,
                                    demo = true,
                                    onSettings = { push(HomeKey, SettingsKey) },
                                    onCategoryClick = { categoryId ->
                                        push(HomeKey, ProductListKey(categoryId))
                                    }
                                )
                            }
                        }
                    }
                    entry<SettingsKey> {
                        SettingsScreen(
                            nickname = visitorName,
                            appearance = appearance,
                            onAppearance = { appearance = it },
                            onLogout = { loginViewModel.logout()},
                            onBack = { back(SettingsKey) }
                        )
                    }
                    entry<ProductListKey> { key ->
                        val category = categories.find { it.id == key.categoryId }
                        ProductListScreen(
                            category = category,
                            onProductClick = { product ->
                                push(key, ProductDetailKey(key.categoryId, product.id))
                            },
                            onBack = { back(key) },
                            onCompare = {
                                if (backStack.lastOrNull() == key && category != null) {
                                    val criteria = category.criteria
                                    val products = category.products
                                    evaluationViewModel.reset()
                                    evaluationViewModel.initEvaluation(
                                        numPairs = criterionPairs(criteria).size,
                                        numCells = products.size * criteria.size
                                    )
                                    push(key, EvaluationKey(category.id, EvaluationStep.Criteria))
                                }
                            },
                        )
                    }
                    entry<ProductDetailKey> { key ->
                        val product = categories.find { it.id == key.categoryId }
                            ?.products?.find { it.id == key.productId }
                        ProductDetailScreen(product, onBack = { back(key) })
                    }
                    entry<EvaluationKey> { key ->
                        val category = categories.find { it.id == key.categoryId }
                        if (category == null) {
                            ScreenContent("Avaliação", { back(key) }) { Text("Categoria não encontrada.") }
                        } else {
                            val criteria = category.criteria
                            val products = category.products
                            val onBack = { back(key) }
                            when (key.step) {
                                EvaluationStep.Criteria -> CriteriaScreen(
                                    criteria = criteria,
                                    judgments = judgments,
                                    rc = rc,
                                    demo = false,
                                    onJudgment = evaluationViewModel::updateJudgment,
                                    onValidate = {
                                        evaluationViewModel.validateAhpConsistency(criteria.size)
                                    },
                                    onDemoConsistency = evaluationViewModel::setDemoRc,
                                    onDemoEqual = {
                                        evaluationViewModel.fillDemoEqualJudgments(criterionPairs(criteria).size)
                                    },
                                    onContinue = { push(key, key.copy(step = EvaluationStep.Values)) },
                                    onBack = onBack,
                                )
                                EvaluationStep.Values -> ValuesScreen(
                                    products = products,
                                    criteria = criteria,
                                    values = values,
                                    onValue = evaluationViewModel::updateValue,
                                    onFillDemo = {
                                        evaluationViewModel.fillDemoValues(products.size * criteria.size)
                                    },
                                    onReview = { push(key, key.copy(step = EvaluationStep.Review)) },
                                    onBack = onBack,
                                )
                                EvaluationStep.Review -> ReviewScreen(
                                    products = products,
                                    criteria = criteria,
                                    values = values,
                                    rc = rc,
                                    judgments = judgments,
                                    state = processingState,
                                    onProcess = {
                                        evaluationViewModel.calculateTopsis(products, criteria, visitorName) {
                                            push(key, key.copy(step = EvaluationStep.Ranking))
                                        }
                                    },
                                    onDemoRanking = {
                                        evaluationViewModel.setDemoRanking(products)
                                        push(key, key.copy(step = EvaluationStep.Ranking))
                                    },
                                    onEditCriteria = {
                                        if (backStack.lastOrNull() == key) {
                                            back(key)
                                            back(key.copy(step = EvaluationStep.Values))
                                        }
                                    },
                                    onBack = onBack,
                                )
                                EvaluationStep.Ranking -> RankingScreen(
                                    ranking = ranking,
                                    demo = false,
                                    onExport = null,
                                    onNewEvaluation = {
                                        evaluationViewModel.reset()
                                        if (backStack.lastOrNull() == key) {
                                            while (backStack.lastOrNull() is EvaluationKey) {
                                                backStack.removeLastOrNull()
                                            }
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