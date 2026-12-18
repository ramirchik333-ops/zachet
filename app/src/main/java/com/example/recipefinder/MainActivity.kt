package com.example.recipefinder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

/**
 * Единственная Activity — контейнер навигации.
 * Навигация между экранами реализована через FragmentManager (п. 2.4 задания).
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, ListFragment())
                .commit()
        }
    }

    /** Второй экран с передачей данных через Bundle. */
    fun openDetail(recipe: Recipe) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, DetailFragment.newInstance(recipe))
            .addToBackStack("detail")
            .commit()
    }

    fun showList() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else if (currentFragment() !is ListFragment) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, ListFragment())
                .commit()
        }
    }

    private fun currentFragment(): Fragment? =
        supportFragmentManager.findFragmentById(R.id.container)

    @Suppress("unused")
    fun isDetailVisible(): Boolean = currentFragment() is DetailFragment
}