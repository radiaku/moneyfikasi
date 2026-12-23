package dev.muffar.moneyfikasi.domain.category

import dev.muffar.moneyfikasi.domain.category.CategoryRepository

class DeleteAllCategories(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke() {
        categoryRepository.deleteAllCategories()
    }
}