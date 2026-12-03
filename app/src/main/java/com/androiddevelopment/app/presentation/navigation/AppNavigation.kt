package com.androiddevelopment.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.androiddevelopment.app.presentation.ui.catalog.sampleCategories
import com.androiddevelopment.app.presentation.ui.screens.home.HomeScreen
import com.androiddevelopment.app.presentation.ui.screens.products.ProductDetailScreen
import com.androiddevelopment.app.presentation.ui.screens.products.ProductListScreen
import com.androiddevelopment.app.presentation.viewmodel.LoginViewModel
import com.androiddevelopment.app.ui.screens.login.LoginScreen

@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(LoginKey)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<LoginKey> {
                LoginScreen(
                    viewModel = loginViewModel,
                    onContinue = {
                        backStack[0] = HomeKey
                    },
                )
            }
            entry<HomeKey> {
                HomeScreen(
                    categories = sampleCategories,
                    onCategoryClick = { categoryId ->
                        if (backStack.lastOrNull() == HomeKey) {
                            backStack.add(ProductListKey(categoryId))
                        }
                    },
                )
            }
            entry<ProductListKey> { key ->
                ProductListScreen(
                    category = sampleCategories.find { it.id == key.categoryId },
                    onProductClick = { productId ->
                        if (backStack.lastOrNull() == key) {
                            backStack.add(ProductDetailKey(key.categoryId, productId))
                        }
                    },
                    onBack = {
                        if (backStack.lastOrNull() == key) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
            entry<ProductDetailKey> { key ->
                val product = sampleCategories.find { it.id == key.categoryId }
                    ?.products?.find { it.id == key.productId }
                ProductDetailScreen(
                    product = product,
                    onBack = {
                        if (backStack.lastOrNull() == key) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
        },
    )
}
