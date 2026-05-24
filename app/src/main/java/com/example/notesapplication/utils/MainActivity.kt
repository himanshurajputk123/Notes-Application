package com.example.notesapplication.utils

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupWithNavController
import com.example.notesapplication.R
import com.example.notesapplication.fragments.NotesFragment
import com.example.notesapplication.models.ThemeManager
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var navHostFragment: NavHostFragment
    private lateinit var navController: NavController
    private lateinit var toolbar: MaterialToolbar
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            false
        }

        // SystemBarStyle.dark(ContextCompat.getColor(this, R.color.purple_700))

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.content_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // theme
        ThemeManager.applyTheme(this)

        toolbar = findViewById(R.id.toolbar)
        drawerLayout = findViewById(R.id.main)
        navigationView = findViewById(R.id.navigation_view)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        setupNavigation()
        setupStartDestination()

        navController.addOnDestinationChangedListener { _, destination, _ ->

            when (destination.id) {

                R.id.logInFragment,
                R.id.signUpFragment -> {
                    toolbar.visibility = View.GONE
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
                }

                else -> {
                    toolbar.visibility = View.VISIBLE
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
                }
            }

            when (destination.id) {

                R.id.notesFragment -> toolbar.title = "Keep Notes"

                R.id.addNotesFragment -> toolbar.title = "Add Note"

                R.id.archiveFragment -> toolbar.title = "Archive"

                R.id.binFragment -> toolbar.title = "Bin"

                R.id.settingsFragment -> toolbar.title = "Settings"

                R.id.helpFeedbackFragment -> toolbar.title = "Help & Feedback"

                R.id.lockedFragment -> toolbar.title = "Locked Notes"

            }
            invalidateOptionsMenu()
        }


    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)

        return when (navController.currentDestination?.id) {
            R.id.notesFragment -> {
                menuInflater.inflate(R.menu.toolbar_menu, menu)
                true
            }

            else -> {
                menu?.clear()
                true
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        when (item.itemId) {

            R.id.sorting_notes -> {

                val sortOptions = arrayOf("Newest", "Oldest", "A-Z", "Z-A")

                AlertDialog.Builder(this)
                    .setTitle("Sort by")
                    .setItems(sortOptions) { _, which ->

                        val type = when (which) {
                            0 -> "NEW"
                            1 -> "OLD"
                            2 -> "A-Z"
                            3 -> "Z-A"
                            else -> "NEW"

                        }

                        val navHostFragment =
                            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment

                        val currentFragment =
                            navHostFragment.childFragmentManager.fragments.firstOrNull()

                        if (currentFragment is NotesFragment) {
                            currentFragment.applySort(type)
                        }
                    }
                    .show()

                return true
            }

            R.id.user_profile -> {

                val navHostFragment =
                    supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
                            as NavHostFragment

                val currentFragment = navHostFragment.childFragmentManager.fragments[0]

                if (currentFragment is NotesFragment) {
                    currentFragment.showProfileBottomSheet()
                }

                return true
            }
        }

        return super.onOptionsItemSelected(item)
    }

    private fun setupStartDestination() {
        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {
            navGraph.setStartDestination(R.id.notesFragment)
        } else {
            navGraph.setStartDestination(R.id.logInFragment)
        }

        navController.graph = navGraph
    }

    private fun setupNavigation() {
        navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.notesFragment,
                R.id.archiveFragment,
                R.id.binFragment,
                R.id.lockedFragment,
                R.id.settingsFragment,
                R.id.helpFeedbackFragment
            ),
            drawerLayout
        )

        toolbar.setupWithNavController(navController, appBarConfiguration)
        navigationView.setupWithNavController(navController)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }


}