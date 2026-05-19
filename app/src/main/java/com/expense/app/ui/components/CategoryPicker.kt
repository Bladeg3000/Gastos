package com.expense.app.ui.components

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class CategoryItem(val id: String, val displayName: String)

val allCategories = listOf(
    CategoryItem("ingreso", ""),
    CategoryItem("mercado", ""),
    CategoryItem("ropa", ""),
    CategoryItem("zapatos", ""),
    CategoryItem("salidas", ""),
    CategoryItem("luz", ""),
    CategoryItem("agua", ""),
    CategoryItem("renta", ""),
    CategoryItem("internet", ""),
    CategoryItem("movil", ""),
    CategoryItem("familia", ""),
    CategoryItem("estudios", ""),
    CategoryItem("varios", "")
)

fun getCategoryDisplayName(categoryId: String): String {
    return when (categoryId) {
        "ingreso" -> "Ingreso"
        "mercado" -> "Mercado"
        "ropa" -> "Ropa"
        "zapatos" -> "Zapatos"
        "salidas" -> "Salidas"
        "luz" -> "Luz"
        "agua" -> "Agua"
        "renta" -> "Renta"
        "internet" -> "Internet"
        "movil" -> "M\u00F3vil"
        "familia" -> "Familia"
        "estudios" -> "Estudios"
        "varios" -> "Varios"
        else -> categoryId
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryGrid(
    selectedCategory: String?,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        maxItemsInEachRow = 3
    ) {
        allCategories.forEach { category ->
            FilterChip(
                selected = selectedCategory == category.id,
                onClick = { onCategorySelected(category.id) },
                label = {
                    Text(
                        text = getCategoryDisplayName(category.id),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}
