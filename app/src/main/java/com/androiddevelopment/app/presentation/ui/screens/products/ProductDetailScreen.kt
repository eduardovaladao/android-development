package com.androiddevelopment.app.presentation.ui.screens.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androiddevelopment.app.presentation.ui.catalog.CatalogProduct

@Composable
fun ProductDetailScreen(
    product: CatalogProduct?,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) {
            Text("Voltar")
        }
        if (product == null) {
            Text("Produto não encontrado.")
        } else {
            Text(product.name, style = MaterialTheme.typography.headlineSmall)
            Text("Modelo: ${product.model}")
            Text("Fabricante: ${product.manufacturer}")
        }
    }
}
