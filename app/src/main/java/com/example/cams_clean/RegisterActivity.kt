package com.example.cams_clean

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var etRoll: TextInputEditText
    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etContact: TextInputEditText
    private lateinit var btnRegister: MaterialButton

    private var role: String = "STUDENT"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        role = intent.getStringExtra("ROLE") ?: "STUDENT"

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        etRoll = findViewById(R.id.etRoll)
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etContact = findViewById(R.id.etContact)
        btnRegister = findViewById(R.id.btnRegister)

        btnRegister.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {

        val rollOrEmpId = etRoll.text.toString().trim()
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (rollOrEmpId.isEmpty() || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->

                val uid = result.user!!.uid

                val userMap = hashMapOf(
                    "uid" to uid,
                    "name" to name,
                    "email" to email,
                    "role" to role,
                    "rollOrEmpId" to rollOrEmpId
                )

                // Save common user
                db.collection("users").document(uid)
                    .set(userMap)
                    .addOnSuccessListener {

                        if (role == "STUDENT") {
                            saveStudent(uid, rollOrEmpId, name, email)
                        } else {
                            saveTeacher(uid, rollOrEmpId, name, email)
                        }
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun saveStudent(uid: String, roll: String, name: String, email: String) {
        val studentMap = hashMapOf(
            "uid" to uid,
            "rollNumber" to roll,
            "name" to name,
            "email" to email
        )

        db.collection("students").document(roll)
            .set(studentMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Student Registered", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun saveTeacher(uid: String, empId: String, name: String, email: String) {
        val teacherMap = hashMapOf(
            "uid" to uid,
            "empId" to empId,
            "name" to name,
            "email" to email
        )

        db.collection("teachers").document(empId)
            .set(teacherMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Teacher Registered", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}
