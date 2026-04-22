package com.example.cams_clean

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.appcompat.app.AlertDialog
class LoginActivity : AppCompatActivity() {

    private var selectedRole = "STUDENT"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 🔹 Stay Logged In check
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val uid = currentUser.uid
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    val role = doc.getString("role")
                    if (role == "STUDENT") {
                        startActivity(Intent(this, StudentDashboardActivity::class.java))
                    } else {
                        startActivity(Intent(this, TeacherDashboardActivity::class.java))
                    }
                    finish()
                }
            return // Exit onCreate early so rest of login setup is skipped
        }

        // ---------- Existing login setup ----------
        val btnStudent = findViewById<Button>(R.id.btnStudent)
        val btnTeacher = findViewById<Button>(R.id.btnTeacher)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val tvForgot = findViewById<TextView>(R.id.tvForgotPassword)
        selectStudent(btnStudent, btnTeacher)

        btnStudent.setOnClickListener {
            selectedRole = "STUDENT"
            selectStudent(btnStudent, btnTeacher)
        }

        btnTeacher.setOnClickListener {
            selectedRole = "TEACHER"
            selectTeacher(btnStudent, btnTeacher)
        }

        tvRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
                    .putExtra("ROLE", selectedRole)
            )
        }
        tvForgot.setOnClickListener {

            val input = EditText(this)

            AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("Enter your email")
                .setView(input)
                .setPositiveButton("Send") { _, _ ->
                    val email = input.text.toString().trim()

                    if (email.isEmpty()) {
                        Toast.makeText(this, "Email required", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Reset link sent 📧", Toast.LENGTH_LONG).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email & Password required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    val uid = FirebaseAuth.getInstance().currentUser!!.uid

                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(uid)
                        .get()
                        .addOnSuccessListener { doc ->
                            val roleFromDb = doc.getString("role")
                            if (roleFromDb == "STUDENT") {
                                startActivity(Intent(this, StudentDashboardActivity::class.java))
                            } else {
                                startActivity(Intent(this, TeacherDashboardActivity::class.java))
                            }
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun selectStudent(s: Button, t: Button) {
        s.setBackgroundTintList(getColorStateList(android.R.color.holo_blue_dark))
        t.setBackgroundTintList(getColorStateList(android.R.color.darker_gray))
    }

    private fun selectTeacher(s: Button, t: Button) {
        t.setBackgroundTintList(getColorStateList(android.R.color.holo_blue_dark))
        s.setBackgroundTintList(getColorStateList(android.R.color.darker_gray))
    }
}