package com.example.cams_clean

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging

class SettingsFragment : Fragment() {

    private var containerId: Int = 0

    private lateinit var btnBack: ImageView
    private lateinit var btnTerms: TextView
    private lateinit var btnPrivacy: TextView
    private lateinit var btnAbout: TextView
    private lateinit var btnLogout: TextView

    private lateinit var switchNotifications: Switch
    private lateinit var switchDarkMode: Switch

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        // ✅ Get container ID
        containerId = arguments?.getInt("containerId") ?: R.id.fragmentContainerStudent

        // 🔙 Back button (NEW FIX)
        btnBack = view.findViewById(R.id.btnBack)

        // ✅ Initialize views
        btnTerms = view.findViewById(R.id.btnTerms)
        btnPrivacy = view.findViewById(R.id.btnPrivacy)
        btnAbout = view.findViewById(R.id.btnAbout)
        btnLogout = view.findViewById(R.id.btnLogout)

        switchNotifications = view.findViewById(R.id.switchNotifications)
        switchDarkMode = view.findViewById(R.id.switchDarkMode)

        // ✅ SharedPreferences
        val prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE)

        // =========================
        // 🔙 BACK BUTTON (FIXED)
        // =========================
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // =========================
        // ✅ NAVIGATION (UNCHANGED)
        // =========================
        btnTerms.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(containerId, TermsFragment())
                .addToBackStack(null)
                .commit()
        }

        btnPrivacy.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(containerId, PrivacyFragment())
                .addToBackStack(null)
                .commit()
        }

        btnAbout.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(containerId, AboutFragment())
                .addToBackStack(null)
                .commit()
        }

        // =========================
        // ✅ LOGOUT (UNCHANGED)
        // =========================
        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    requireActivity().finish()
                }
                .setNegativeButton("No", null)
                .show()
        }

        // =========================
        // 🔔 NOTIFICATIONS (FIXED PROPERLY)
        // =========================
        val isNotifOn = prefs.getBoolean("notifications", true)
        switchNotifications.isChecked = isNotifOn

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->

            // 💾 Save state
            prefs.edit().putBoolean("notifications", isChecked).apply()

            if (isChecked) {
                FirebaseMessaging.getInstance().subscribeToTopic("all_students")
            } else {
                FirebaseMessaging.getInstance().unsubscribeFromTopic("all_students")
            }
        }

        // =========================
        // 🌙 DARK MODE (WORKING)
        // =========================
        val isDark = prefs.getBoolean("dark_mode", false)
        switchDarkMode.isChecked = isDark
        AppCompatDelegate.setDefaultNightMode(
            if (isDark)
                AppCompatDelegate.MODE_NIGHT_YES
            else
                AppCompatDelegate.MODE_NIGHT_NO
        )
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->

            prefs.edit().putBoolean("dark_mode", isChecked).apply()

            AppCompatDelegate.setDefaultNightMode(
                if (isChecked)
                    AppCompatDelegate.MODE_NIGHT_YES
                else
                    AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        return view
    }
}