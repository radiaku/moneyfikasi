package dev.muffar.moneyfikasi.domain.category

import java.util.UUID

class GetCategoryById(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(id: UUID): Category? {
        return categoryRepository.getCategoryById(id)
    }
}