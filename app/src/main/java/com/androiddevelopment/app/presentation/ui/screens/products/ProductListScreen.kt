package com.androiddevelopment.app.presentation.ui.screens.products

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.androiddevelopment.app.presentation.ui.screens.CatalogCard
import com.androiddevelopment.app.presentation.ui.screens.CatalogHeader
import com.androiddevelopment.app.presentation.ui.screens.CatalogPage
import com.androiddevelopment.app.domain.model.Category
import com.androiddevelopment.app.domain.model.Product

@Composable
fun ProductListScreen(
    category: Category?,
    onBack: () -> Unit,
    onProductClick: (Product) -> Unit,
    onCompare: () -> Unit,
    error: String? = null,
) {
    CatalogPage {
        item { TextButton(onClick = onBack) { Text("Voltar") } }
        when {
            error != null -> item { Text(error, color = MaterialTheme.colorScheme.error) }
            category == null -> item { Text("Categoria não encontrada.") }
            else -> {
                item { CatalogHeader(category.name, category.description) }
                item {
                    Button(
                        onClick = onCompare,
                        enabled = category.products.size >= 2,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Iniciar comparação") }
                }
                if (category.products.size < 2) {
                    item {
                        Text(
                            if (category.products.isEmpty()) "Nenhum produto nesta categoria."
                            else "São necessários pelo menos dois produtos para comparar.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(category.products, key = { it.id }) { product ->
                    CatalogCard(product.name, product.model, isCategory = false) {
                        onProductClick(product)
                    }
                }
            }
        }
    }
}