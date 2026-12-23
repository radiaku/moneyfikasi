package dev.muffar.moneyfikasi.domain.category

import java.util.UUID

class DeleteCategory(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(id: UUID) {
        categoryRepository.deleteCategory(id)
    }
}