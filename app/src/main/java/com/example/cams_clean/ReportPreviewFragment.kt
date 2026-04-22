package com.example.cams_clean

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*
import android.widget.ImageView
class ReportPreviewFragment : Fragment() {

    private lateinit var tvReport: TextView
    private lateinit var btnDownload: Button
    private lateinit var btnSharePdf: Button
    private lateinit var tvFileLocation: TextView

    private var activityList = mutableListOf<NoticeModel>()
    private var teacherName = "Teacher"
    private var teacherDesignation = ""

    private var generatedFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val list = arguments?.getSerializable("activity_list") as? ArrayList<NoticeModel>
        list?.let { activityList.addAll(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_report_preview, container, false)
        // 🔙 Back button
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        tvReport = view.findViewById(R.id.tvReport)
        btnDownload = view.findViewById(R.id.btnDownloadPdf)
        btnSharePdf = view.findViewById(R.id.btnSharePdf)
        tvFileLocation = view.findViewById(R.id.tvFileLocation)

        generateReport()
        fetchTeacherDetails()

        btnDownload.setOnClickListener {

            Toast.makeText(requireContext(), "Generating PDF...", Toast.LENGTH_SHORT).show()

            Thread {
                val file = generatePdf()

                requireActivity().runOnUiThread {
                    generatedFile = file

                    tvFileLocation.text = "Saved to: Documents/${file.name}"
                    Toast.makeText(requireContext(), "PDF saved successfully ✅", Toast.LENGTH_SHORT).show()
                }
            }.start()
        }

        btnSharePdf.setOnClickListener {

            if (generatedFile == null) {
                Toast.makeText(requireContext(), "Please download PDF first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            sharePdf(generatedFile!!)
        }

        return view
    }

    private fun fetchTeacherDetails() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    teacherName = doc.getString("name") ?: "Teacher"
                    teacherDesignation = doc.getString("designation") ?: ""
                }
        }
    }

    private fun generateReport() {
        var workshop = 0
        var cultural = 0
        var sports = 0
        val activityNames = StringBuilder()

        for (activity in activityList) {
            activityNames.append("• ").append(activity.title).append("\n")
            when (activity.type) {
                "Workshop" -> workshop++
                "Cultural" -> cultural++
                "Sports" -> sports++
            }
        }

        val reportText = """
        Teacher Activity Report

        Total Activities: ${activityList.size}

        Workshops: $workshop
        Cultural: $cultural
        Sports: $sports

        Activities Conducted:

        $activityNames

        Summary:

        During this period, ${activityList.size} activities were conducted including Workshop, Cultural and Sports events which encouraged student participation.
        """.trimIndent()

        tvReport.text = reportText
    }

    private fun generatePdf(): File {

        val sdf = SimpleDateFormat("ddMMyyyy_HHmmss", Locale.getDefault())
        val timeStamp = sdf.format(Date())
        val fileName = "activity_report_$timeStamp.pdf"

        val file = File(
            requireContext().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            fileName
        )

        try {
            val document = PdfDocument()

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint()

            // Logo
            val logo = BitmapFactory.decodeResource(resources, R.drawable.college_logo)
            val scaledLogo = android.graphics.Bitmap.createScaledBitmap(logo, 100, 100, false)
            canvas.drawBitmap(scaledLogo, 40f, 20f, paint)

            // Header
            paint.textSize = 20f
            paint.isFakeBoldText = true
            canvas.drawText("PES Ravi S. Naik College of Arts & Science", 160f, 60f, paint)
            paint.textSize = 16f
            canvas.drawText("Farmagudi, Goa", 160f, 85f, paint)

            paint.textSize = 18f
            canvas.drawText("Teacher Activity Report", 200f, 120f, paint)

            // Teacher Info
            paint.textSize = 14f
            paint.isFakeBoldText = false
            canvas.drawText("Teacher: $teacherName", 40f, 170f, paint)
            canvas.drawText("Designation: $teacherDesignation", 40f, 190f, paint)

            var y = 240f

            var workshop = 0
            var cultural = 0
            var sports = 0

            for ((index, activity) in activityList.withIndex()) {

                // Page break BEFORE writing block
                if (y > 700) {
                    document.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    y = 40f
                }

                val cal = Calendar.getInstance()
                cal.timeInMillis = activity.eventDate
                val date = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH)+1}/${cal.get(Calendar.YEAR)}"

                // Title
                paint.isFakeBoldText = true
                canvas.drawText("${index + 1}) ${activity.title}", 40f, y, paint)
                paint.isFakeBoldText = false
                y += 25

                // Date & Type
                canvas.drawText("Date: $date", 40f, y, paint)
                y += 22
                canvas.drawText("Type: ${activity.type}", 40f, y, paint)
                y += 22

                // Description label
                val desc = activity.description?.replace("\n", " ") ?: "No description"

                val textWidth = 500  // paragraph width

                val textPaint = android.text.TextPaint()
                textPaint.textSize = paint.textSize
                textPaint.typeface = paint.typeface

                val staticLayout = android.text.StaticLayout.Builder
                    .obtain(desc, 0, desc.length, textPaint, textWidth)
                    .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(8f, 1f)
                    .build()

                canvas.save()
                canvas.translate(40f, y)
                staticLayout.draw(canvas)
                canvas.restore()

                y += staticLayout.height + 20

                // Image (first image)
                if (!activity.imageUrls.isNullOrEmpty()) {
                    try {
                        val imageUrl = activity.imageUrls!![0]

                        android.util.Log.d("PDF_IMAGE", "Glide Loading: $imageUrl")

                        val futureTarget = com.bumptech.glide.Glide.with(requireContext())
                            .asBitmap()
                            .load(imageUrl)
                            .submit()

                        val bitmap = futureTarget.get()

                        if (bitmap != null) {
                            android.util.Log.d("PDF_IMAGE", "Glide SUCCESS")

                            val scaled = android.graphics.Bitmap.createScaledBitmap(bitmap, 250, 180, false)
                            val pageWidth = 595
                            val imageWidth = 250f

                            val x = (pageWidth - imageWidth) / 2f

                            canvas.drawBitmap(scaled, x, y, paint)
                            y += 200
                        } else {
                            android.util.Log.e("PDF_IMAGE", "Bitmap NULL ❌")
                        }

                        com.bumptech.glide.Glide.with(requireContext()).clear(futureTarget)

                    } catch (e: Exception) {
                        android.util.Log.e("PDF_IMAGE", "Glide error", e)
                    }
                }

                y += 22

                when (activity.type) {
                    "Workshop" -> workshop++
                    "Cultural" -> cultural++
                    "Sports" -> sports++
                }
            }

            // Summary
            if (y > 700) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = 40f
            }

            paint.isFakeBoldText = true
            canvas.drawText("Activity Summary", 40f, y, paint)
            paint.isFakeBoldText = false

            y += 30
            canvas.drawText("Total Activities: ${activityList.size}", 40f, y, paint)
            y += 25
            canvas.drawText("Workshops: $workshop", 40f, y, paint)
            y += 25
            canvas.drawText("Cultural Activities: $cultural", 40f, y, paint)
            y += 25
            canvas.drawText("Sports Activities: $sports", 40f, y, paint)

            document.finishPage(page)
            document.writeTo(FileOutputStream(file))
            document.close()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error creating PDF ❌", Toast.LENGTH_SHORT).show()
        }

        return file
    }

    private fun sharePdf(file: File) {
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "application/pdf"
        intent.putExtra(Intent.EXTRA_STREAM, uri)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        startActivity(Intent.createChooser(intent, "Share Report"))
    }
}