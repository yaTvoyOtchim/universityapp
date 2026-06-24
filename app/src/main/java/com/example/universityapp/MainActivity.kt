package com.example.universityapp

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.universityapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navHostView: View

    private var systemBarBottomInset: Int = 0
    private var systemBarLeftInset: Int = 0
    private var systemBarRightInset: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        navHostView = findViewById(R.id.nav_host_fragment)

        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
        binding.bottomNavigationView.setupWithNavController(navController)
        configureWindowInsets()

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.roleSelectionFragment,
                R.id.authFragment,
                R.id.attendanceSessionFragment,
                R.id.attendanceHistoryFragment -> {
                    updateBottomNavigationVisibility(isVisible = false)
                }

                else -> {
                    updateBottomNavigationVisibility(isVisible = true)
                }
            }
        }
    }

    private fun configureWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.coordinator) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            systemBarBottomInset = systemBars.bottom
            systemBarLeftInset = systemBars.left
            systemBarRightInset = systemBars.right
            updateScaffoldInsets()
            insets
        }
        ViewCompat.requestApplyInsets(binding.coordinator)
    }

    private fun updateBottomNavigationVisibility(isVisible: Boolean) {
        binding.bottomNavigationView.visibility = if (isVisible) View.VISIBLE else View.GONE
        updateScaffoldInsets()
    }

    private fun updateScaffoldInsets() {
        binding.bottomNavigationView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            leftMargin =
                resources.getDimensionPixelSize(R.dimen.bottom_nav_margin_horizontal) + systemBarLeftInset
            rightMargin =
                resources.getDimensionPixelSize(R.dimen.bottom_nav_margin_horizontal) + systemBarRightInset
            bottomMargin =
                resources.getDimensionPixelSize(R.dimen.bottom_nav_margin_bottom) + systemBarBottomInset
        }

        val contentBottomPadding = if (binding.bottomNavigationView.visibility == View.VISIBLE) {
            resources.getDimensionPixelSize(R.dimen.bottom_nav_height) +
                resources.getDimensionPixelSize(R.dimen.bottom_nav_margin_bottom) +
                systemBarBottomInset +
                resources.getDimensionPixelSize(R.dimen.bottom_nav_content_clearance)
        } else {
            0
        }

        navHostView.updatePadding(bottom = contentBottomPadding)
    }
}
