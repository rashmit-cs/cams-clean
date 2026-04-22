package com.example.cams_clean

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        bottomNav = findViewById(R.id.bottomNavStudent)

        // ✅ Load default fragment
        if (savedInstanceState == null) {
            loadFragment(StudentHomeFragment())
        }

        // Subscribe to "students" topic
        FirebaseMessaging.getInstance().subscribeToTopic("students")
            .addOnSuccessListener {
                println("Student subscribed to notifications")
            }
            .addOnFailureListener {
                println("Student failed to subscribe to notifications")
            }

        // ✅ Get FCM token and save to Firestore
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            println("FCM TOKEN: $token")

            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                FirebaseFirestore.getInstance().collection("users")
                    .document(uid)
                    .update("fcmToken", token)
                    .addOnSuccessListener {
                        println("FCM token saved to Firestore")
                    }
                    .addOnFailureListener { e ->
                        println("Failed to save FCM token: ${e.message}")
                    }
            }
        }

        // Bottom navigation item clicks
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {

                R.id.nav_home -> {
                    loadFragment(StudentHomeFragment())
                    true
                }

                R.id.nav_events -> {
                    loadFragment(StudentEventsFragment())
                    true
                }

                R.id.nav_notifications -> {
                    loadFragment(StudentNotificationsFragment())
                    true
                }

                R.id.nav_profile -> {
                    loadFragment(StudentProfileFragment())
                    true
                }

                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerStudent, fragment)
            .commit()
    }
}