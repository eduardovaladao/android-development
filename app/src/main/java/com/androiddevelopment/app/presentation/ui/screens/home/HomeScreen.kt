package com.androiddevelopment.app.presentation.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.androiddevelopment.app.presentation.ui.catalog.CatalogCategory
import com.androiddevelopment.app.presentation.ui.screens.CatalogCard
import com.androiddevelopment.app.presentation.ui.screens.CatalogHeader
import com.androiddevelopment.app.presentation.ui.screens.CatalogPage

@Composable
fun HomeScreen(
    categories: List<CatalogCategory>,
    onCategoryClick: (Int) -> Unit,
    onSettings: () -> Unit,
    demo: Boolean = false,
    error: String? = null,
) {
    CatalogPage {
        item {
            Column {
                TextButton(onClick = onSettings) { Text("Configurações") }
                CatalogHeader("Categorias", "Escolha o tipo de produto que você quer comparar.")
            }
        }
        if (demo) {
            item {
                Text(
                    "Catálogo de demonstração",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        when {
            error != null -> item { Text(error, color = MaterialTheme.colorScheme.error) }
            categories.isEmpty() -> item { Text("Nenhuma categoria disponível.") }
            else -> items(categories, key = { it.id }) { category ->
                CatalogCard(category.name, category.description, isCategory = true) {
                    onCategoryClick(category.id)
                }
            }
        }
    }
}
