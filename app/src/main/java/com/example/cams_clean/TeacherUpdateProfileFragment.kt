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

class TeacherUpdateProfileFragment : Fragment() {

    private lateinit var etName: EditText
    private lateinit var etDepartment: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnSave: Button
    private lateinit var etDesignation: EditText  // ✅ NEW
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
        etDesignation = view.findViewById(R.id.etDesignation)  // ✅ NEW
        loadTeacherData()

        btnSave.setOnClickListener {
            updateTeacherProfile()
        }

        return view
    }

    // ✅ Load existing data
    private fun loadTeacherData() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etName.setText(doc.getString("name") ?: "")
                    etDepartment.setText(doc.getString("department") ?: "")
                    etEmail.setText(doc.getString("email") ?: "")
                    etDesignation.setText(doc.getString("designation") ?: "")  // ✅ NEW
                }
            }
    }

    // ✅ Update profile
    private fun updateTeacherProfile() {

        val name = etName.text.toString().trim()
        val dept = etDepartment.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val designation = etDesignation.text.toString().trim()  // ✅ NEW
        // 🔴 validation
        if (designation.isEmpty() || name.isEmpty() || dept.isEmpty() || email.isEmpty()) {
            Toast.makeText(requireContext(),
                "All fields required",
                Toast.LENGTH_SHORT).show()
            return
        }

        val uid = auth.currentUser?.uid ?: return

        val updates = hashMapOf<String, Any>(
            "name" to name,
            "department" to dept,
            "email" to email,
            "designation" to designation  // ✅ NEW
        )

        // ✅ update USERS collection
        db.collection("users")
            .document(uid)
            .update(updates)
            .addOnSuccessListener {

                // ✅ ALSO update teachers collection
                db.collection("teachers")
                    .document(uid)
                    .update(updates)

                Toast.makeText(
                    requireContext(),
                    "Profile Updated ✅",
                    Toast.LENGTH_SHORT
                ).show()

                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(
                    requireContext(),
                    it.message,
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}