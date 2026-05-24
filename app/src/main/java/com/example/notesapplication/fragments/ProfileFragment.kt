package com.example.notesapplication.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.notesapplication.R
import com.example.notesapplication.database.NoteDataBase
import com.example.notesapplication.repositories.NoteRepository
import com.example.notesapplication.viewModel.NoteViewModel
import com.example.notesapplication.viewModel.NoteViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileFragment : Fragment() {
    private lateinit var viewModel: NoteViewModel
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnLogout: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.profile_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvName = view.findViewById(R.id.tv_name)
        tvEmail = view.findViewById(R.id.tv_email)
        btnLogout = view.findViewById(R.id.btn_logout)

        val dao = NoteDataBase.getDatabase(requireContext()).getNoteDao()
        val repo = NoteRepository(
            dao,
            FirebaseFirestore.getInstance(),
            FirebaseAuth.getInstance()
        )
        val factory = NoteViewModelFactory(repo)

        viewModel = ViewModelProvider(requireActivity(), factory)[NoteViewModel::class.java]

        loadUser()

        btnLogout.setOnClickListener {
            logoutUser()
        }
    }

    private fun loadUser() {
        viewModel.getUserDetails { user ->
            if (user != null) {
                tvName.text = user.name
                tvEmail.text = user.email
            }
        }
    }

    private fun logoutUser() {

        FirebaseAuth.getInstance().signOut()
        viewModel.clearAllNotes()

        findNavController().navigate(
            R.id.action_profile_to_login,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.notesFragment, true)
                .build()
        )
    }
}