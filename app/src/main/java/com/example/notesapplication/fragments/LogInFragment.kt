package com.example.notesapplication.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.notesapplication.R
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class LogInFragment : Fragment() {
    private lateinit var etEmailIdLogin: TextInputEditText
    private lateinit var etPasswordLogin: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var tvSignUp: TextView
    private lateinit var tvForgotPassword: TextView
    private lateinit var checkBoxLogIn: CheckBox

    private val firebaseAuth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.login_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        etEmailIdLogin = view.findViewById(R.id.etEmailIdLogIn)
        etPasswordLogin = view.findViewById(R.id.etPasswordLogIn)
        btnLogin = view.findViewById(R.id.btnLogIn)
        tvSignUp = view.findViewById(R.id.tvSignUp)
        tvForgotPassword = view.findViewById(R.id.tvForgotPassword)
        checkBoxLogIn = view.findViewById(R.id.checkBoxLogIn)

        btnLogin.setOnClickListener {
            logInUser()
        }

        tvSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_signup)
        }

    }

    override fun onStart() {
        super.onStart()

        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            findNavController().navigate(R.id.action_login_to_notes)
        }
    }

    private fun logInUser() {
        val email = etEmailIdLogin.text.toString().trim()
        val password = etPasswordLogin.text.toString().trim()

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailIdLogin.error = "Enter valid email"
            return
        }

        if (password.isEmpty()) {
            etPasswordLogin.error = "Enter Password"
            return
        }
        btnLogin.isEnabled = false

        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                btnLogin.isEnabled = true
                if (task.isSuccessful) {
                    findNavController().navigate(
                        R.id.action_login_to_notes,
                        null,
                        androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.logInFragment, true)
                            .build()
                    )
                } else {
                    Toast.makeText(
                        requireContext(),
                        task.exception?.localizedMessage ?: "Login failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}