package com.example.recipefinder

import java.io.Serializable

/** Модель рецепта, единая для сети и локального демо-набора. */
data class Recipe(
    val id: Int,
    val title: String,
    val imageUrl: String? = null,
    val localImage: Int = 0,
    val calories: Int = 0,
    val readyInMinutes: Int = 0,
    val servings: Int = 0,
    val summary: String = ""
) : Serializable

data class RecipeDto(
    val id: Int,
    val title: String,
    val image: String? = null,
    val readyInMinutes: Int? = null,
    val servings: Int? = null,
    val nutrition: NutritionDto? = null
)

data class NutritionDto(val nutrients: List<NutrientDto>? = null)

data class NutrientDto(val name: String? = null, val amount: Double? = null, val unit: String? = null)

data class SearchResponse(
    val results: List<RecipeDto>? = null,
    val status: String? = null,
    val message: String? = null
)

fun RecipeDto.toRecipe(): Recipe {
    val kcal = nutrition?.nutrients
        ?.firstOrNull { it.name.equals("Calories", ignoreCase = true) }
        ?.amount
        ?.toInt() ?: 0
    return Recipe(
        id = id,
        title = title,
        imageUrl = image,
        localImage = 0,
        calories = kcal,
        readyInMinutes = readyInMinutes ?: 0,
        servings = servings ?: 0,
        summary = ""
    )
}