package dev.muffar.moneyfikasi.domain.category

import dev.muffar.moneyfikasi.domain.category.Category
import dev.muffar.moneyfikasi.domain.category.CategoryRepository
import kotlinx.coroutines.flow.Flow

class GetAllCategories(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(): Flow<List<Category>> {
        return categoryRepository.getAllCategories()
    }
} 