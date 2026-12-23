package dev.muffar.moneyfikasi.domain.category

class SaveAllCategories(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke(categories: List<Category>) {
        categoryRepository.saveAllCategories(categories)
    }
}