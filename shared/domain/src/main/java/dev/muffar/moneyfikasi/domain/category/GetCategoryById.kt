package dev.muffar.moneyfikasi.domain.category

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryRepository
import java.util.UUID

class GetCategoryById(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(id: UUID): Category? {
        return categoryRepository.getCategoryById(id)
    }
}