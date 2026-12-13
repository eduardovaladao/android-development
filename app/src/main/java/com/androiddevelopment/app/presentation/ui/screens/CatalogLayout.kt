package com.androiddevelopment.app.presentation.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun CatalogPage(content: LazyListScope.() -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

@Composable
internal fun CatalogHeader(title: String, supportingText: String? = null) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            supportingText?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
internal fun CatalogCard(title: String, subtitle: String, isCategory: Boolean, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                val color = LocalContentColor.current
                Canvas(Modifier.padding(12.dp).size(20.dp)) {
                    val stroke = Stroke(1.6.dp.toPx())
                    val cell = size.width * 0.34f
                    val radius = CornerRadius(2.dp.toPx())
                    if (isCategory) {
                        for (x in listOf(0.08f, 0.58f)) {
                            for (y in listOf(0.08f, 0.58f)) {
                                drawRoundRect(color, Offset(size.width * x, size.height * y), Size(cell, cell), radius, style = stroke)
                            }
                        }
                    } else {
                        drawRoundRect(color, Offset(size.width * 0.12f, size.height * 0.12f),
                            Size(size.width * 0.76f, size.height * 0.76f), radius, style = stroke)
                        drawLine(color, Offset(size.width * 0.32f, size.height * 0.37f),
                            Offset(size.width * 0.68f, size.height * 0.37f), stroke.width)
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val chevronColor = MaterialTheme.colorScheme.primary
            Canvas(Modifier.size(14.dp)) {
                val middle = Offset(size.width * 0.7f, center.y)
                val stroke = 1.6.dp.toPx()
                drawLine(chevronColor, Offset(size.width * 0.35f, size.height * 0.2f), middle, stroke)
                drawLine(chevronColor, middle, Offset(size.width * 0.35f, size.height * 0.8f), stroke)
            }
        }
    }
}
