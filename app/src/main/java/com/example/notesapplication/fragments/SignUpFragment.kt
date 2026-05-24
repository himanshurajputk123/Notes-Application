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
import com.google.firebase.firestore.FirebaseFirestore

class SignUpFragment : Fragment() {
    private lateinit var etNameSignUp: TextInputEditText
    private lateinit var etEmailIdSignUp: TextInputEditText
    private lateinit var etPasswordSignUp: TextInputEditText
    private lateinit var checkBoxSignUp: CheckBox
    private lateinit var tvTermsAndCondition: TextView
    private lateinit var btnSignUp: Button
    private lateinit var tvSignIn: TextView
    private lateinit var firebaseStore: FirebaseFirestore
    private lateinit var firebaseAuth: FirebaseAuth
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.signup_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        etNameSignUp = view.findViewById(R.id.etNameSignUp)
        etEmailIdSignUp = view.findViewById(R.id.etEmailIdSignUp)
        etPasswordSignUp = view.findViewById(R.id.etPasswordSignUp)
        checkBoxSignUp = view.findViewById(R.id.checkBoxSignUp)
        tvTermsAndCondition = view.findViewById(R.id.tv_terms_and_condition)
        btnSignUp = view.findViewById(R.id.btnSingUp)
        tvSignIn = view.findViewById(R.id.tvSignIn)

        firebaseAuth = FirebaseAuth.getInstance()
        firebaseStore = FirebaseFirestore.getInstance()

        btnSignUp.setOnClickListener {
            signUpUser()
        }

        tvSignIn.setOnClickListener {
            findNavController().navigate(R.id.action_signup_to_login)
        }
    }

    private fun signUpUser() {

        val name = etNameSignUp.text.toString().trim()
        val email = etEmailIdSignUp.text.toString().trim()
        val password = etPasswordSignUp.text.toString().trim()

        when {
            name.isEmpty() -> {
                etNameSignUp.error = "Enter Name"
                return
            }

            email.isEmpty() -> {
                etEmailIdSignUp.error = "Enter Email"
                return
            }

            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                etEmailIdSignUp.error = "Enter valid email"
                return
            }

            password.isEmpty() -> {
                etPasswordSignUp.error = "Enter Password"
                return
            }

            password.length < 6 -> {
                etPasswordSignUp.error = "Minimum 6 characters required"
                return
            }

            !checkBoxSignUp.isChecked -> {
                Toast.makeText(requireContext(), "Accept terms & conditions", Toast.LENGTH_SHORT)
                    .show()
                return
            }
        }


        btnSignUp.isEnabled = false
        btnSignUp.text = "Signing Up..."


        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val firebaseUser = task.result?.user ?: return@addOnCompleteListener
                    val userId = firebaseUser.uid

                    val profileUpdate = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build()

                    firebaseUser.updateProfile(profileUpdate)
                        .addOnCompleteListener { profileTask ->
                            if (profileTask.isSuccessful) {


                                val user = hashMapOf(
                                    "name" to name,
                                    "email" to email
                                )

                                firebaseStore.collection("users")
                                    .document(userId)
                                    .set(user)
                                    .addOnSuccessListener {

                                        Toast.makeText(
                                            requireContext(),
                                            "Sign Up Successful",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        findNavController().navigate(
                                            R.id.action_signup_to_notes,
                                            null,
                                            androidx.navigation.NavOptions.Builder()
                                                .setPopUpTo(R.id.signUpFragment, true)
                                                .build()
                                        )
                                    }
                                    .addOnFailureListener { e ->

                                        firebaseAuth.currentUser?.delete()

                                        Toast.makeText(
                                            requireContext(),
                                            "Failed to save user data: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        resetButton()
                                    }
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "Failed to update profile name.",
                                    Toast.LENGTH_LONG
                                ).show()
                                resetButton()
                            }
                        }
                } else {
                    Toast.makeText(
                        requireContext(),
                        task.exception?.message ?: "Signup failed",
                        Toast.LENGTH_LONG
                    ).show()

                    resetButton()
                }
            }
    }

    private fun resetButton() {
        btnSignUp.isEnabled = true
        btnSignUp.text = "Sign Up"
    }
}