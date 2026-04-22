package com.example.cams_clean

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.*
import com.bumptech.glide.Glide
class NoticeDetailFragment : Fragment() {

    private lateinit var tvTitle: TextView
    private lateinit var tvDesc: TextView
    private lateinit var tvType: TextView
    private lateinit var tvBy: TextView
    private lateinit var tvLink: TextView

    private lateinit var tvDept: TextView
    private lateinit var tvYear: TextView
    private lateinit var tvDate: TextView

    private lateinit var btnOpenPdf: Button

    private lateinit var imgMain: ImageView
    private lateinit var img1: ImageView
    private lateinit var img2: ImageView
    private lateinit var img3: ImageView
    private lateinit var img4: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_notice_detail, container, false)
        // 🔙 Back button
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Initialize views
        tvTitle = view.findViewById(R.id.tvDetailTitle)
        tvDesc = view.findViewById(R.id.tvDetailDesc)
        tvType = view.findViewById(R.id.tvDetailType)
        tvBy = view.findViewById(R.id.tvDetailBy)
        tvLink = view.findViewById(R.id.tvDetailLink)

        tvDept = view.findViewById(R.id.tvDetailDept)
        tvYear = view.findViewById(R.id.tvDetailYear)
        tvDate = view.findViewById(R.id.tvDetailDate)

        btnOpenPdf = view.findViewById(R.id.btnOpenPdf)
        imgMain = view.findViewById(R.id.imgDetailMain)
        img1 = view.findViewById(R.id.imgDetail1)
        img2 = view.findViewById(R.id.imgDetail2)
        img3 = view.findViewById(R.id.imgDetail3)
        img4 = view.findViewById(R.id.imgDetail4)

        // SAFELY get NoticeModel from arguments
        val notice = arguments?.getSerializable("notice") as? NoticeModel
        if (notice == null) {
            Toast.makeText(requireContext(), "Notice data not found", Toast.LENGTH_SHORT).show()
            return view
        }

        // Populate fields
        tvTitle.text = notice.title
        tvDesc.text = notice.description
        tvType.text = "Type: ${notice.type}"

        val name = notice.createdByName ?: "Unknown"
        val designation = notice.createdByDesignation ?: ""

        tvBy.text = if (designation.isNotBlank()) {
            "By $designation $name"
        } else {
            "By $name"
        }

        tvDept.text = "Department: ${notice.department ?: "N/A"}"
        tvYear.text = "Year: " + when (notice.year) {
            "FY" -> "First Year"
            "SY" -> "Second Year"
            "TY" -> "Third Year"
            else -> "All Years"
        }

        if (notice.eventDate != 0L) {
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            tvDate.text = "Date: ${sdf.format(Date(notice.eventDate))}"
        }

        // Handle link
        if (notice.link.isNotBlank()) {
            tvLink.visibility = View.VISIBLE
            tvLink.setOnClickListener {
                var url = notice.link
                if (!url.startsWith("http")) url = "https://$url"
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        } else {
            tvLink.visibility = View.GONE
        }

        // Handle PDF
        if (notice.pdfUrl.isNotBlank()) {
            btnOpenPdf.visibility = View.VISIBLE
            btnOpenPdf.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(notice.pdfUrl)))
            }
        } else {
            btnOpenPdf.visibility = View.GONE
        }

// 🔥 ADD THIS BELOW
        val images = notice.imageUrls

        if (!images.isNullOrEmpty()) {

            Glide.with(requireContext())
                .load(images[0])
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(imgMain)

            if (images.size > 1)
                Glide.with(requireContext()).load(images[1]).into(img1)

            if (images.size > 2)
                Glide.with(requireContext()).load(images[2]).into(img2)

            if (images.size > 3)
                Glide.with(requireContext()).load(images[3]).into(img3)

            if (images.size > 4)
                Glide.with(requireContext()).load(images[4]).into(img4)
        }

        return view
    }
}
