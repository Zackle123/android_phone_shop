package com.filip.phoneshop

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.filip.phoneshop.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationBarView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // Top-level = no Up arrow (keep details OUT so it still shows Up)
        val topLevel = setOf(
            R.id.productListFragment,
            R.id.cartFragment,
            R.id.profileFragment
        )
        val appBarConfig = AppBarConfiguration(topLevel)

        // Toolbar + Nav
        binding.toolbar.setupWithNavController(navController, appBarConfig)

        // BottomNav + Nav
        binding.bottomNav.setupWithNavController(navController)
        binding.bottomNav.labelVisibilityMode = NavigationBarView.LABEL_VISIBILITY_UNLABELED

        // ✅ Show bottom nav on these destinations (includes ProductDetail)
        val showBottomOn = setOf(
            R.id.productListFragment,
            R.id.cartFragment,
            R.id.profileFragment,
            R.id.productDetailFragment    // <-- make it visible on details
        )

        navController.addOnDestinationChangedListener { _, dest, _ ->
            binding.bottomNav.visibility =
                if (showBottomOn.contains(dest.id)) View.VISIBLE else View.GONE
        }
    }
}
