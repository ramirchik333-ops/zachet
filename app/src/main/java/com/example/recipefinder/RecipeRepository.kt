package com.example.recipefinder

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface RecipeApi {
    @GET("recipes/complexSearch")
    suspend fun search(
        @Query("apiKey") key: String,
        @Query("query") query: String,
        @Query("number") number: Int = 14,
        @Query("addRecipeInformation") addInfo: Boolean = true,
        @Query("addRecipeNutrition") addNutrition: Boolean = true
    ): SearchResponse
}

/** Результат загрузки: список + подпись источника (онлайн/офлайн). */
data class FeedResult(val recipes: List<Recipe>, val source: String, val errorHint: String? = null)

class RecipeRepository(@Suppress("unused") private val context: Context) {

    private val api: RecipeApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.spoonacular.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecipeApi::class.java)
    }

    suspend fun search(query: String): FeedResult = withContext(Dispatchers.IO) {
        try {
            val response = api.search(API_KEY, query.trim().ifEmpty { "chicken" })
            val parsed = response.results?.map { it.toRecipe() }.orEmpty()
            if (parsed.isEmpty()) {
                FeedResult(demoFeed(query), "демо-набор", "Spoonacular не прислал результатов")
            } else {
                FeedResult(parsed, "Spoonacular API")
            }
        } catch (e: Exception) {
            // Нет сети или лимит ключа — показываем встроенные рецепты, чтобы демо работало офлайн.
            FeedResult(demoFeed(query), "демо-набор (офлайн)", e.message)
        }
    }

    private fun demoFeed(query: String): List<Recipe> {
        val q = query.trim()
        if (q.isEmpty()) return DemoRecipes.all
        val filtered = DemoRecipes.all.filter {
            it.title.contains(q, true) || it.summary.contains(q, true)
        }
        return filtered.ifEmpty { DemoRecipes.all }
    }

    companion object {
        const val API_KEY = "daf3ab47b406041b94439c7f79b079e303692530"
    }
}