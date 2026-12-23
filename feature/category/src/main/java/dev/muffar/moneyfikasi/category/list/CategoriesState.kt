package dev.muffar.moneyfikasi.category.list

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryType

data class CategoriesState(
    val categories : List<Category> = emptyList(),
    val tabs : List<String> = CategoryType.entries.map { it.name }.reversed(),
)
