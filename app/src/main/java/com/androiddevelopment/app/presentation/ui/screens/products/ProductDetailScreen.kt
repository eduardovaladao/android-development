package com.androiddevelopment.app.presentation.ui.screens.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import com.androiddevelopment.app.domain.model.Product

@Composable
fun ProductDetailScreen(
    product: Product?,
    onBack: () -> Unit,
) {
    ScreenContent(product?.name ?: "Detalhes do produto", onBack, highlightTitle = true) {
        if (product == null) {
            Text("Produto não encontrado.")
        } else {
            // Placeholder visual no lugar da foto antiga
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.name.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            OutlinedCard(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ficha do produto", style = MaterialTheme.typography.titleMedium)
                    Text("Modelo: ${product.model}")
                    Text("Fabricante: ${product.manufacturer}")
                }
            }
        }
    }
}