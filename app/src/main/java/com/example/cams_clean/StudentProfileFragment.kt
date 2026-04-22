package com.example.cams_clean

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.ImageView // ✅ added
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Toast
class StudentProfileFragment : Fragment(R.layout.fragment_student_profile) {

    private lateinit var tvName: TextView
    private lateinit var tvRoll: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvContact: TextView

    private lateinit var btnUpdateProfile: Button
    private lateinit var btnSignOut: Button
    private lateinit var tvCourse: TextView
    private lateinit var tvDepartment: TextView
    private lateinit var tvYear: TextView
    private lateinit var btnFeedback: TextView
    private lateinit var btnReportBug: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvName = view.findViewById(R.id.tvName)
        tvRoll = view.findViewById(R.id.tvRoll)
        tvEmail = view.findViewById(R.id.tvEmail)
        tvContact = view.findViewById(R.id.tvContact)
        tvCourse = view.findViewById(R.id.tvCourse)
        tvDepartment = view.findViewById(R.id.tvDepartment)
        tvYear = view.findViewById(R.id.tvYear)

        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile)
        btnSignOut = view.findViewById(R.id.btnSignOut)
        btnFeedback = view.findViewById(R.id.btnFeedback)
        btnReportBug = view.findViewById(R.id.btnReportBug)

        // ✅ SETTINGS BUTTON (NEW - NO CHANGE TO EXISTING CODE)
        val btnSettings = view.findViewById<ImageView>(R.id.btnSettings)

        btnSettings.setOnClickListener {

            val fragment = SettingsFragment()

            val bundle = Bundle()
            bundle.putString("role", "student")
            bundle.putInt("containerId", R.id.fragmentContainerStudent) // ✅ ADD THIS LINE

            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.fragmentContainerStudent,
                    fragment
                ) // ✅ CORRECT // ✅ Use correct container ID
                .addToBackStack(null)
                .commit()
        }

        loadStudentProfile()
        setupUpdate()
        setupLogout()
        // 📤 Send Feedback
        btnFeedback.setOnClickListener {

            val container = android.widget.LinearLayout(requireContext())
            container.setPadding(40, 20, 40, 10)

            val input = android.widget.EditText(requireContext())
            input.hint = "Write your feedback..."
            input.minLines = 4
            input.maxLines = 6

            container.addView(input)

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Send Feedback")
                .setView(container)
                .setPositiveButton("Submit") { _, _ ->

                    val message = input.text.toString().trim()

                    if (message.length < 5) {
                        Toast.makeText(requireContext(), "Please enter feedback", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setPositiveButton

                    val user = FirebaseAuth.getInstance().currentUser

                    val data = hashMapOf(
                        "message" to message,
                        "type" to "feedback",
                        "userId" to uid,
                        "userEmail" to (user?.email ?: "unknown"),
                        "userName" to (user?.displayName ?: "Student"),
                        "userRole" to "student",
                        "timestamp" to System.currentTimeMillis()
                    )

                    FirebaseFirestore.getInstance()
                        .collection("feedbacks") // 🔥 single collection
                        .add(data)
                        .addOnSuccessListener {
                            Toast.makeText(requireContext(), "Feedback sent ✅", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

// 🐞 Report Bug
        btnReportBug.setOnClickListener {

            val container = android.widget.LinearLayout(requireContext())
            container.setPadding(40, 20, 40, 10)

            val input = android.widget.EditText(requireContext())
            input.hint = "Describe the issue..."
            input.minLines = 4
            input.maxLines = 6

            container.addView(input)

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Report Bug")
                .setView(container)
                .setPositiveButton("Submit") { _, _ ->

                    val message = input.text.toString().trim()

                    if (message.isEmpty()) {
                        Toast.makeText(requireContext(), "Please describe the issue", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setPositiveButton

                    val user = FirebaseAuth.getInstance().currentUser

                    val data = hashMapOf(
                        "message" to message,
                        "type" to "bug",
                        "userId" to uid,
                        "userEmail" to (user?.email ?: "unknown"),
                        "userName" to (user?.displayName ?: "Student"),
                        "userRole" to "student",
                        "timestamp" to System.currentTimeMillis()
                    )

                    FirebaseFirestore.getInstance()
                        .collection("feedbacks") // 🔥 SAME collection
                        .add(data)
                        .addOnSuccessListener {
                            Toast.makeText(requireContext(), "Bug reported ✅", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(requireContext(), "Failed ❌", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    private fun loadStudentProfile() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                tvName.text = doc.getString("name") ?: "—"
                tvEmail.text = doc.getString("email") ?: "—"
                tvContact.text = doc.getString("phone") ?: "—"
                tvRoll.text = "Roll Number: " + (doc.getString("roll") ?: "—")

                tvCourse.text = "Course: " + (doc.getString("course") ?: "—")
                tvDepartment.text = "Department: " + (doc.getString("department") ?: "—")
                tvYear.text = "Year: " + (doc.getString("year") ?: "—")
            }
    }

    override fun onResume() {
        super.onResume()
        loadStudentProfile()
    }

    private fun setupUpdate() {
        btnUpdateProfile.setOnClickListener {

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerStudent, EditStudentProfileFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupLogout() {
        btnSignOut.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            requireActivity().finish()
        }
    }
}