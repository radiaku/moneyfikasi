package dev.muffar.moneyfikasi.domain.category

import dev.muffar.moneyfikasi.domain.category.CategoryRepository
import java.util.UUID

class DeleteCategory(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(id: UUID) {
        categoryRepository.deleteCategory(id)
    }
}