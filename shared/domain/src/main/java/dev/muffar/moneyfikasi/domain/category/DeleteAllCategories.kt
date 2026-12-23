package dev.muffar.moneyfikasi.domain.category

class DeleteAllCategories(
    private val categoryRepository: CategoryRepository,
) {

    suspend operator fun invoke() {
        categoryRepository.deleteAllCategories()
    }
}