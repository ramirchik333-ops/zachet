package com.example.recipefinder

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.core.content.getSystemService
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.recipefinder.databinding.DialogEditBinding
import com.example.recipefinder.databinding.FragmentListBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Экран 1: список рецептов с фото, поиском и панелью последнего выбранного рецепта. */
class ListFragment : Fragment(R.layout.fragment_list) {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ListViewModel
    private lateinit var adapter: RecipeAdapter
    private val prefs by lazy { Prefs(requireContext()) }
    private var lastQuery: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentListBinding.bind(view)
        viewModel = ViewModelProvider(this)[ListViewModel::class.java]

        adapter = RecipeAdapter { recipe ->
            prefs.saveLast(recipe)
            showLastCard(recipe)
            (activity as? MainActivity)?.openDetail(recipe)
        }
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.searchButton.setOnClickListener { runSearch() }
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch(); true
            } else false
        }
        binding.lastCardEdit.setOnClickListener { openEditDialog() }
        binding.lastCard.setOnClickListener {
            prefs.loadLast()?.let { (activity as? MainActivity)?.openDetail(it) }
        }

        observe()
        prefs.loadLast()?.let { showLastCard(it) }
        binding.searchInput.setText(lastQuery)
        if (viewModel.state.value?.items.isNullOrEmpty()) runSearch()
    }

    private fun observe() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.progress.visibility = if (state.loading) View.VISIBLE else View.GONE
            binding.emptyView.visibility =
                if (!state.loading && state.items.isEmpty()) View.VISIBLE else View.GONE
            binding.recycler.visibility = if (state.items.isEmpty()) View.GONE else View.VISIBLE
            binding.sourceLabel.text = state.source
            adapter.submit(state.items)
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.error.value = null
            }
        }
    }

    private fun runSearch() {
        val imm = requireContext().getSystemService<android.view.inputmethod.InputMethodManager>()
        imm?.hideSoftInputFromWindow(binding.searchInput.windowToken, 0)
        lastQuery = binding.searchInput.text?.toString().orEmpty()
        viewModel.search(lastQuery)
    }

    private fun showLastCard(recipe: Recipe) {
        binding.lastCard.visibility = View.VISIBLE
        binding.lastTitle.text = recipe.title
        binding.lastCalories.text = getString(R.string.kcal_value, recipe.calories)
        binding.lastMeta.text = getString(R.string.last_meta, recipe.readyInMinutes, recipe.servings)
        binding.lastThumb.setImageDrawable(null)
        binding.lastThumb.setBackgroundResource(R.drawable.bg_thumb)
        if (recipe.imageUrl != null && recipe.localImage == 0) {
            Glide.with(this).load(recipe.imageUrl).centerCrop().into(binding.lastThumb)
        } else {
            binding.lastThumb.setImageResource(
                if (recipe.localImage != 0) recipe.localImage else R.drawable.ic_placeholder
            )
        }
    }

    /** Редактирование введённых данных (п. 2.3): имя рецепта и калорийность. */
    private fun openEditDialog() {
        val current = prefs.loadLast() ?: return
        val dialogBinding = DialogEditBinding.inflate(layoutInflater)
        dialogBinding.editTitle.setText(current.title)
        dialogBinding.editCalories.setText(current.calories.toString())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_dialog_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val newTitle = dialogBinding.editTitle.text?.toString().orEmpty().trim()
                val newCalories = dialogBinding.editCalories.text?.toString()
                    ?.toIntOrNull()?.coerceAtLeast(0) ?: current.calories
                if (newTitle.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.title_required, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                prefs.updateLast(newTitle, newCalories)?.let { showLastCard(it) }
                Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_QUERY, binding.searchInput.text?.toString().orEmpty())
    }

    override fun onDestroyView() {
        binding.recycler.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val KEY_QUERY = "query"
    }
}