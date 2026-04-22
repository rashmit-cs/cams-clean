package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class AboutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_about, container, false)

        val tvContent = view.findViewById<TextView>(R.id.tvAboutContent)

        tvContent.text = """
            About App
            
            CAMS (College Activity Management System)
            
            Version: 1.0
            
            This app helps manage activity, notifications,
            and communication between students and teachers.
            
            Developed for academic use.
        """.trimIndent()

        return view
    }
}