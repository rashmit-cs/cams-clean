package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class TermsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_terms, container, false)

        val tvContent = view.findViewById<TextView>(R.id.tvTermsContent)

        tvContent.text = """
            Terms & Conditions
            
            1. This app is for educational use only.
            2. Users must provide correct information.
            3. Misuse of the system may lead to account suspension.
            4. Admin reserves the right to modify features anytime.
            
            By using this app, you agree to these terms.
        """.trimIndent()

        return view
    }
}