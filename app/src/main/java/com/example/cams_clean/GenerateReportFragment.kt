package com.example.cams_clean

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.util.Calendar
import android.widget.ImageView
class GenerateReportFragment : Fragment() {

    private lateinit var btnStartDate: Button
    private lateinit var btnEndDate: Button
    private lateinit var tvActivityCount: TextView
    private lateinit var btnNext: Button

    private var startDate: Long = 0L
    private var endDate: Long = 0L

    // ⭐ Store activities for report
    private var activityList = mutableListOf<NoticeModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_generate_report,
            container,
            false
        )
// 🔙 Back button
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        val recentContainer = view.findViewById<LinearLayout>(R.id.recentPdfContainer)

        btnStartDate = view.findViewById(R.id.btnStartDate)
        btnEndDate = view.findViewById(R.id.btnEndDate)
        tvActivityCount = view.findViewById(R.id.tvActivityCount)
        btnNext = view.findViewById(R.id.btnNext)

        // 🔥 Load recent PDFs
        loadRecentPdfs(recentContainer)

        btnStartDate.setOnClickListener {
            pickDate { date ->
                startDate = date
                btnStartDate.text = "Start: ${formatDate(date)}"
                checkActivities()
            }
        }

        btnEndDate.setOnClickListener {
            pickDate { date ->
                endDate = date
                btnEndDate.text = "End: ${formatDate(date)}"
                checkActivities()
            }
        }

        btnNext.setOnClickListener {

            if (activityList.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "No activities in selected range",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val fragment = ReportPreviewFragment()

            val bundle = Bundle()
            bundle.putSerializable("activity_list", ArrayList(activityList))
            bundle.putLong("startDate", startDate)
            bundle.putLong("endDate", endDate)

            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        return view
    }

    // 📅 Date Picker
    private fun pickDate(callback: (Long) -> Unit) {

        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->

                val cal = Calendar.getInstance()
                cal.set(year, month, day)

                callback(cal.timeInMillis)

            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // 🔎 Fetch activities
    private fun checkActivities() {

        if (startDate == 0L || endDate == 0L) return

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("notices")
            .whereEqualTo("createdBy", uid)
            .whereGreaterThanOrEqualTo("eventDate", startDate)
            .whereLessThanOrEqualTo("eventDate", endDate)
            .get()
            .addOnSuccessListener { docs ->

                activityList.clear()

                for (doc in docs) {
                    val notice = doc.toObject(NoticeModel::class.java)
                    activityList.add(notice)
                }

                tvActivityCount.text =
                    "Activities Found: ${activityList.size}"
            }
            .addOnFailureListener {
                tvActivityCount.text = "Error fetching activities"
            }
    }

    // 🗓 Date format
    private fun formatDate(time: Long): String {

        val cal = Calendar.getInstance()
        cal.timeInMillis = time

        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)

        return "$day/$month/$year"
    }

    // 🔥 LOAD RECENT PDFs
    private fun loadRecentPdfs(container: LinearLayout) {

        val folder = requireContext().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)

        container.removeAllViews()

        val files = folder?.listFiles()

        if (files.isNullOrEmpty()) {
            val tv = TextView(requireContext())
            tv.text = "No recent PDFs"
            tv.setPadding(10, 10, 10, 10)
            container.addView(tv)
            return
        }

        val sortedFiles = files.sortedByDescending { it.lastModified() }

        for (file in sortedFiles) {

            if (!file.name.endsWith(".pdf")) continue

            val tv = TextView(requireContext())
            tv.text = file.name
            tv.textSize = 16f
            tv.setPadding(10, 16, 10, 16)
            tv.setTextColor(resources.getColor(android.R.color.holo_blue_dark))

            tv.setOnClickListener {
                openPdf(file)
            }

            container.addView(tv)
        }
    }

    // 🔥 OPEN PDF
    private fun openPdf(file: File) {

        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION

        startActivity(intent)
    }
}