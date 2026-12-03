package com.androiddevelopment.app.presentation.ui.screens.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androiddevelopment.app.presentation.ui.catalog.CatalogCategory

@Composable
fun ProductListScreen(
    category: CatalogCategory?,
    onBack: () -> Unit,
    onProductClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TextButton(onClick = onBack) {
                Text("Voltar")
            }
        }
        if (category == null) {
            item {
                Text("Categoria não encontrada.")
            }
        } else {
            item {
                Text(category.name, style = MaterialTheme.typography.headlineSmall)
            }
            items(category.products, key = { it.id }) { product ->
                Card(
                    onClick = { onProductClick(product.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(product.name, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
