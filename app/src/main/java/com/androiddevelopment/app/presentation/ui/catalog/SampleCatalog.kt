package com.androiddevelopment.app.presentation.ui.catalog

data class CatalogProduct(
    val id: Int,
    val name: String,
    val model: String,
    val manufacturer: String,
    val photoResId: Int? = null,
)

data class CatalogCategory(
    val id: Int,
    val name: String,
    val description: String,
    val products: List<CatalogProduct>,
)

internal val sampleCategories = listOf(
    CatalogCategory(
        id = 1,
        name = "Celulares",
        description = "Compare opções de smartphones.",
        products = listOf(
            CatalogProduct(1, "Celular A", "CA-100", "Fabricante A"),
            CatalogProduct(2, "Celular B", "CB-200", "Fabricante B"),
            CatalogProduct(3, "Celular C", "CC-300", "Fabricante C"),
        ),
    ),
    CatalogCategory(
        id = 2,
        name = "Notebooks",
        description = "Compare opções de computadores portáteis.",
        products = listOf(
            CatalogProduct(4, "Notebook A", "NA-100", "Fabricante A"),
            CatalogProduct(5, "Notebook B", "NB-200", "Fabricante B"),
            CatalogProduct(6, "Notebook C", "NC-300", "Fabricante C"),
        ),
    ),
)
