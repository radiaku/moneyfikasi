package dev.muffar.moneyfikasi.data.category

import dev.muffar.moneyfikasi.data.category.CategoryEntity
import dev.muffar.moneyfikasi.domain.category.Category

fun CategoryEntity.toModel(): Category {
    return Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = type,
        isActive = isActive,
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = type,
        isActive = isActive,
    )
}

fun List<CategoryEntity>.mapToModel(): List<Category> {
    return map { it.toModel() }
}

fun List<Category>.mapToEntity(): List<CategoryEntity> {
    return map { it.toEntity() }
}