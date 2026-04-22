package com.example.cams_clean

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class TeacherDashboardActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_dashboard)

        bottomNav = findViewById(R.id.bottomNav)
        fabAdd = findViewById(R.id.fabAdd)

        // ✅ Load default fragment first time only
        if (savedInstanceState == null) {
            loadFragment(TeacherHomeFragment())
        }

        // ✅ Bottom navigation
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {

                R.id.nav_home -> {
                    fabAdd.show()
                    loadFragment(TeacherHomeFragment())
                    true
                }

                R.id.nav_posts -> {
                    fabAdd.hide()
                    loadFragment(MyPostsFragment())
                    true
                }

                R.id.nav_profile -> {
                    fabAdd.hide()
                    loadFragment(TeacherProfileFragment())
                    true
                }

                else -> false
            }
        }

        // ✅ FAB → Create Event
        fabAdd.setOnClickListener {
            loadFragment(CreateEventFragment())
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
