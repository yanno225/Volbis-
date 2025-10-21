package com.dev.maquis_mobile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.dev.maquis_mobile.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupNavigation()
            setupAnimations()
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
            e.printStackTrace()
        }
    }

    private fun setupNavigation() {
        try {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment

            if (navHostFragment == null) {
                Log.e("MainActivity", "NavHostFragment not found")
                return
            }

            val navController = navHostFragment.navController

            // Lier la BottomNavigationView au NavController
            binding.bottomNavView.setupWithNavController(navController)

            // Gérer le clic sur le FAB avec animation
            binding.fab.setOnClickListener {
                // Animation de rotation et scale
                it.animate()
                    .rotationBy(360f)
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(200)
                    .withEndAction {
                        it.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(200)
                            .start()
                    }
                    .start()

                // Lancer l'activité d'ajout de produit
                val intent = Intent(this, AddEditBoissonActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in setupNavigation", e)
            e.printStackTrace()
        }
    }

    private fun setupAnimations() {
        // Animation d'apparition du FAB
        binding.fab.apply {
            scaleX = 0f
            scaleY = 0f
            postDelayed({
                animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .setStartDelay(100)
                    .start()
            }, 200)
        }
    }
}
