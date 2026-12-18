package com.example.recipefinder

import android.content.Context
import android.content.SharedPreferences

/**
 * Хранит последний выбранный рецепт и его калорийность
 * (п. 2.1 задания). Данные переживают перезапуск приложения и поворот экрана.
 */
class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun saveLast(recipe: Recipe) {
        sp.edit()
            .putInt(KEY_ID, recipe.id)
            .putString(KEY_TITLE, recipe.title)
            .putInt(KEY_CALORIES, recipe.calories)
            .putString(KEY_IMAGE_URL, recipe.imageUrl)
            .putInt(KEY_LOCAL_IMAGE, recipe.localImage)
            .putString(KEY_SUMMARY, recipe.summary)
            .putInt(KEY_TIME, recipe.readyInMinutes)
            .putInt(KEY_SERVINGS, recipe.servings)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadLast(): Recipe? {
        val title = sp.getString(KEY_TITLE, null) ?: return null
        return Recipe(
            id = sp.getInt(KEY_ID, 0),
            title = title,
            imageUrl = sp.getString(KEY_IMAGE_URL, null),
            localImage = sp.getInt(KEY_LOCAL_IMAGE, 0),
            calories = sp.getInt(KEY_CALORIES, 0),
            readyInMinutes = sp.getInt(KEY_TIME, 0),
            servings = sp.getInt(KEY_SERVINGS, 0),
            summary = sp.getString(KEY_SUMMARY, "").orEmpty()
        )
    }

    /** Функция редактирования (п. 2.3): пользователь меняет название и калорийность. */
    fun updateLast(title: String, calories: Int): Recipe? {
        val current = loadLast() ?: return null
        val updated = current.copy(title = title.trim().ifEmpty { current.title }, calories = calories)
        saveLast(updated)
        return updated
    }

    fun clear() = sp.edit().clear().apply()

    private companion object {
        const val FILE = "recipe_prefs"
        const val KEY_ID = "last_id"
        const val KEY_TITLE = "last_title"
        const val KEY_CALORIES = "last_calories"
        const val KEY_IMAGE_URL = "last_image_url"
        const val KEY_LOCAL_IMAGE = "last_local_image"
        const val KEY_SUMMARY = "last_summary"
        const val KEY_TIME = "last_time"
        const val KEY_SERVINGS = "last_servings"
        const val KEY_SAVED_AT = "last_saved_at"
    }
}