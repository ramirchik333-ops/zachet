package com.example.recipefinder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.recipefinder.databinding.DialogEditBinding
import com.example.recipefinder.databinding.FragmentDetailBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Экран 2: детали рецепта. Данные приходят с первого экрана через Bundle (передача данных).
 */
class DetailFragment : Fragment(R.layout.fragment_detail) {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var recipe: Recipe
    private val prefs by lazy { Prefs(requireContext()) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetailBinding.bind(view)

        recipe = arguments?.getSerializable(ARG_RECIPE) as? Recipe ?: run {
            (activity as? MainActivity)?.showList(); return
        }

        bind(recipe)

        binding.backButton.setOnClickListener { (activity as? MainActivity)?.showList() }
        binding.editButton.setOnClickListener { openEditDialog() }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    (activity as? MainActivity)?.showList()
                }
            }
        )
    }

    private fun bind(item: Recipe) {
        binding.detailImage.setImageResource(
            if (item.localImage != 0) item.localImage else R.drawable.dish_pasta
        )
        if (item.imageUrl != null && item.localImage == 0) {
            Glide.with(this).load(item.imageUrl).into(binding.detailImage)
        }
        binding.detailTitle.text = item.title
        binding.detailCalories.text = getString(R.string.kcal_value, item.calories)
        binding.detailTime.text = getString(R.string.minutes_value, item.readyInMinutes)
        binding.detailServings.text = getString(R.string.servings_value, item.servings)
        binding.detailSummary.text = item.summary
        binding.detailBadge.text = getString(R.string.last_saved_hint)
    }

    /** Редактирование прямо на экране деталей: изменения сохраняются в SharedPreferences. */
    private fun openEditDialog() {
        val dialogBinding = DialogEditBinding.inflate(layoutInflater)
        dialogBinding.editTitle.setText(recipe.title)
        dialogBinding.editCalories.setText(recipe.calories.toString())
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.edit_dialog_title)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val title = dialogBinding.editTitle.text?.toString().orEmpty().trim()
                val calories = dialogBinding.editCalories.text?.toString()
                    ?.toIntOrNull()?.coerceAtLeast(0) ?: recipe.calories
                if (title.isEmpty()) {
                    Toast.makeText(requireContext(), R.string.title_required, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                recipe = recipe.copy(title = title, calories = calories)
                prefs.saveLast(recipe)
                bind(recipe)
                Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_RECIPE = "arg_recipe"

        fun newInstance(recipe: Recipe): DetailFragment = DetailFragment().apply {
            arguments = Bundle().apply { putSerializable(ARG_RECIPE, recipe) }
        }
    }
}