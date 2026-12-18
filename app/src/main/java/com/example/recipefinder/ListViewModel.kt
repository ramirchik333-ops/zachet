package com.example.recipefinder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/** ViewModel переживает поворот экрана, поэтому список не перезагружается заново. */
class ListViewModel(app: Application) : AndroidViewModel(app) {

    data class State(
        val items: List<Recipe> = emptyList(),
        val loading: Boolean = false,
        val source: String = ""
    )

    val state = MutableLiveData(State())
    val error = MutableLiveData<String?>(null)

    private val repo by lazy { RecipeRepository(getApplication()) }

    fun search(query: String) {
        state.value = state.value?.copy(loading = true) ?: State(loading = true)
        viewModelScope.launch {
            val result = try {
                repo.search(query)
            } catch (e: Exception) {
                error.value = e.message
                FeedResult(emptyList(), "ошибка")
            }
            state.value = State(result.recipes, false, result.source)
            if (result.recipes.isEmpty() && result.errorHint != null) error.value = result.errorHint
        }
    }
}