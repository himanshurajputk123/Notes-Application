package com.example.notesapplication.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.notesapplication.R
import com.example.notesapplication.database.NoteDataBase
import com.example.notesapplication.models.ThemeManager
import com.example.notesapplication.repositories.NoteRepository
import com.example.notesapplication.viewModel.NoteViewModel
import com.example.notesapplication.viewModel.NoteViewModelFactory
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SettingsFragment : Fragment() {
    private lateinit var themeLayout: LinearLayout
    private lateinit var tvThemeValue: TextView
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var deleteAllNotesLayout: LinearLayout
    private lateinit var logoutLayout: LinearLayout
    private lateinit var createNewAccountLayout: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.settings_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val dao = NoteDataBase.getDatabase(requireContext()).getNoteDao()
        val repository =
            NoteRepository(dao, FirebaseFirestore.getInstance(), FirebaseAuth.getInstance())

        noteViewModel = ViewModelProvider(
            requireActivity(),
            NoteViewModelFactory(repository)
        )[NoteViewModel::class.java]


        themeLayout = view.findViewById(R.id.theme_layout)
        tvThemeValue = view.findViewById(R.id.tv_theme_value)
        logoutLayout = view.findViewById(R.id.logout_layout)
        createNewAccountLayout = view.findViewById(R.id.newAccount_layout)

        deleteAllNotesLayout = view.findViewById(R.id.deleteAllNotes_layout)

        val prefs = requireContext().getSharedPreferences("settings", 0)
        val mode = prefs.getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

        tvThemeValue.text = when (mode) {
            AppCompatDelegate.MODE_NIGHT_NO -> "Light"
            AppCompatDelegate.MODE_NIGHT_YES -> "Dark"
            else -> "System Default"
        }

        themeLayout.setOnClickListener {

            val options = arrayOf("Light", "Dark", "System Default")

            AlertDialog.Builder(requireContext())
                .setTitle("Choose Theme")
                .setItems(options) { _, which ->

                    val mode = when (which) {
                        0 -> AppCompatDelegate.MODE_NIGHT_NO
                        1 -> AppCompatDelegate.MODE_NIGHT_YES
                        else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

                    }
                    ThemeManager.saveTheme(requireContext(), mode)
                    AppCompatDelegate.setDefaultNightMode(mode)
                    tvThemeValue.text = options[which]

                }
                .show()
        }

        deleteAllNotesLayout.setOnClickListener {

            AlertDialog.Builder(requireContext())
                .setTitle("Delete all notes?")
                .setMessage("This action cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->

                    noteViewModel.clearAllNotes()

                    Snackbar.make(requireView(), "All notes deleted", Snackbar.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        logoutLayout.setOnClickListener {

            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout") { _, _ ->

                    FirebaseAuth.getInstance().signOut()
                    Snackbar.make(requireView(), "Logged out", Snackbar.LENGTH_SHORT).show()

                    val navOptions = androidx.navigation.NavOptions.Builder()
                        .setPopUpTo(R.id.nav_graph, true)
                        .setLaunchSingleTop(true)
                        .build()

                    findNavController().navigate(R.id.logInFragment, null, navOptions)

                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        createNewAccountLayout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("New Account")
                .setMessage("Are you sure you want to create a new account?")
                .setPositiveButton("Yes") { _, _ ->

                    FirebaseAuth.getInstance().signOut()
                    Snackbar.make(requireView(), "Logged out", Snackbar.LENGTH_SHORT).show()

                    val navOptions = androidx.navigation.NavOptions.Builder()
                        .setPopUpTo(R.id.nav_graph, true)
                        .setLaunchSingleTop(true)
                        .build()

                    findNavController().navigate(R.id.signUpFragment, null, navOptions)

                }
                .setNegativeButton("No", null)
                .show()

        }

    }
}