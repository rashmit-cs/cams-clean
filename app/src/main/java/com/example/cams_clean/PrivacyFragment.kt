package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class PrivacyFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_privacy, container, false)

        val tvContent = view.findViewById<TextView>(R.id.tvPrivacyContent)

        tvContent.text = """
            Privacy Policy
            
            1. Your data is stored securely.
            2. We do not share your data with third parties.
            3. Only required information is collected.
            4. You can request data deletion anytime.
            
            Your privacy is important to us.
        """.trimIndent()

        return view
    }
}