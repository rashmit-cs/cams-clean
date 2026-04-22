package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UpdateProfileFragment : Fragment() {

    private lateinit var etName: EditText
    private lateinit var etDepartment: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnSave: Button

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(
            R.layout.fragment_teacher_update_profile,
            container,
            false
        )

        etName = view.findViewById(R.id.etName)
        etDepartment = view.findViewById(R.id.etDepartment)
        etEmail = view.findViewById(R.id.etEmail)
        btnSave = view.findViewById(R.id.btnSave)

        btnSave.setOnClickListener {
            updateProfile()
        }

        loadCurrentData()

        return view
    }

    // ✅ Load existing data
    private fun loadCurrentData() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("teachers")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etName.setText(doc.getString("name") ?: "")
                    etDepartment.setText(doc.getString("department") ?: "")
                    etEmail.setText(doc.getString("email") ?: "")
                }
            }
    }

    // ✅ Update profile
    private fun updateProfile() {
        val name = etName.text.toString().trim()
        val dept = etDepartment.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty() || dept.isEmpty() || email.isEmpty()) {
            Toast.makeText(requireContext(), "All fields required", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = auth.currentUser?.uid ?: return

        val updates = hashMapOf<String, Any>(
            "name" to name,
            "department" to dept,
            "email" to email
        )

        // ✅ update teachers collection
        db.collection("teachers")
            .document(uid)
            .update(updates)
            .addOnSuccessListener {

                // ✅ also update users collection
                db.collection("users")
                    .document(uid)
                    .update(updates)

                Toast.makeText(requireContext(), "Profile Updated ✅", Toast.LENGTH_SHORT).show()

                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_LONG).show()
            }
    }
}