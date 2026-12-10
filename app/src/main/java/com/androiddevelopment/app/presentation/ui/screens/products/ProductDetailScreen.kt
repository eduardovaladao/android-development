package com.androiddevelopment.app.presentation.ui.screens.products

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.androiddevelopment.app.presentation.ui.catalog.CatalogProduct
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent

@Composable
fun ProductDetailScreen(
    product: CatalogProduct?,
    onBack: () -> Unit,
) {
    ScreenContent(product?.name ?: "Detalhes do produto", onBack, highlightTitle = true) {
        if (product == null) {
            Text("Produto não encontrado.")
        } else {
            product.photoResId?.let { photo ->
                Image(
                    painter = painterResource(photo),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                )
            }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ficha do produto", style = MaterialTheme.typography.titleMedium)
                    Text("Modelo: ${product.model}")
                    Text("Fabricante: ${product.manufacturer}")
                }
            }
        }
    }
}
