package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EditStudentProfileFragment : Fragment() {

    private lateinit var etRoll: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText

    private lateinit var spCourse: Spinner
    private lateinit var spDepartment: Spinner
    private lateinit var spYear: Spinner

    private lateinit var btnSave: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_edit_student_profile,
            container,
            false
        )

        etRoll = view.findViewById(R.id.etRoll)
        etEmail = view.findViewById(R.id.etEmail)
        etPhone = view.findViewById(R.id.etPhone)

        spCourse = view.findViewById(R.id.spCourse)
        spDepartment = view.findViewById(R.id.spDepartment)
        spYear = view.findViewById(R.id.spYear)

        btnSave = view.findViewById(R.id.btnSaveProfile)

        setupDropdowns()
        loadExistingData()
        saveProfile()

        return view
    }

    private fun setupDropdowns() {

        val courses = arrayOf("BSc", "BA", "Arts")
        val departments = arrayOf("Computer Science", "Mathematics", "Economics", "English", "Sociology", "Chemistry")
        val years = arrayOf("FY", "SY", "TY")

        spCourse.adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, courses)

        spDepartment.adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, departments)

        spYear.adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, years)
    }

    private fun loadExistingData() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                etRoll.setText(doc.getString("roll"))
                etEmail.setText(doc.getString("email"))
                etPhone.setText(doc.getString("phone"))

                // Get dropdown values from Firestore
                val course = doc.getString("course")
                val department = doc.getString("department")
                val year = doc.getString("year")

                // Set spinners to the loaded values
                setSpinnerSelection(spCourse, course)
                setSpinnerSelection(spDepartment, department)
                setSpinnerSelection(spYear, year)
            }
    }

    // ✅ This function must be OUTSIDE loadExistingData
    private fun setSpinnerSelection(spinner: Spinner, value: String?) {
        if (value == null) return

        val adapter = spinner.adapter as ArrayAdapter<String>
        val position = adapter.getPosition(value)

        if (position >= 0) {
            spinner.setSelection(position)
        }
    }

    private fun saveProfile() {

        btnSave.setOnClickListener {

            val uid = FirebaseAuth.getInstance().currentUser?.uid

            if (uid == null) {
                Toast.makeText(requireContext(),"User not found",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = hashMapOf(
                "roll" to etRoll.text.toString(),
                "email" to etEmail.text.toString(),
                "phone" to etPhone.text.toString(),
                "course" to spCourse.selectedItem.toString(),
                "department" to spDepartment.selectedItem.toString(),
                "year" to spYear.selectedItem.toString()
            )

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update(data as Map<String, Any>)
                .addOnSuccessListener {

                    Toast.makeText(
                        requireContext(),
                        "Profile Updated",
                        Toast.LENGTH_SHORT
                    ).show()

                    parentFragmentManager.popBackStack()
                }
        }
    }
}