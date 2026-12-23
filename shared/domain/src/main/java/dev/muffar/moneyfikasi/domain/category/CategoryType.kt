package dev.muffar.moneyfikasi.domain.category

enum class CategoryType {
    EXPENSE,
    INCOME,;

    companion object{
        fun fromString(string: String): CategoryType {
            return entries.first { it.name == string }
        }
    }
}