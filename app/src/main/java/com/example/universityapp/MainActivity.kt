package com.example.universityapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.universityapp.databinding.ActivityMainBinding
import com.example.universityapp.model.UserSession

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navController = findNavController(R.id.nav_host_fragment)
        binding.bottomNavigationView.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.roleSelectionFragment, R.id.authFragment -> {
                    binding.bottomNavigationView.visibility = View.GONE
                }

                else -> {
                    updateBottomNavByRole()
                    binding.bottomNavigationView.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun updateBottomNavByRole() {
        val isNewsEditor = UserSession.currentUser?.role == "news_editor"
        binding.bottomNavigationView.menu.findItem(R.id.scheduleFragment)?.isVisible = !isNewsEditor
    }
}
