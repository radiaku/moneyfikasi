package dev.muffar.moneyfikasi.domain.category

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryRepository

class SaveAllCategories(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(categories: List<Category>) {
        categoryRepository.saveAllCategories(categories)
    }
}