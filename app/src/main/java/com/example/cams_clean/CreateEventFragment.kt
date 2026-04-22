package com.example.cams_clean

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import io.github.jan.supabase.storage.storage
import android.widget.ImageView

class CreateEventFragment : Fragment() {

    private lateinit var btnCultural: Button
    private lateinit var btnWorkshop: Button
    private lateinit var btnSports: Button

    private var noticeType: String = "Cultural"
    private var isEvent: Boolean = true
    private lateinit var spinnerYear: Spinner
    private var selectedYear: String = "All"
    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etLink: EditText
    private lateinit var btnPublish: Button
    private lateinit var btnUploadPdf: Button
    private lateinit var tvPdfName: TextView
    private lateinit var btnEventDate: Button
    private lateinit var btnDelete: Button

    private lateinit var photoBox1: FrameLayout
    private lateinit var imgEvent1: ImageView
    private lateinit var smallPhoto1: ImageView
    private lateinit var smallPhoto2: ImageView
    private lateinit var smallPhoto3: ImageView
    private lateinit var smallPhoto4: ImageView

    private var editingNotice: NoticeModel? = null
    private var editingNoticeId: String? = null

    private var selectedPhotoIndex = -1
    private val PICK_IMAGE = 201

    private var pdfUri: Uri? = null
    private val PICK_PDF = 101
    private var eventDate: Long = 0L
    private val imageUris = mutableMapOf<Int, Uri>()
    private fun requestImagePermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requireActivity().requestPermissions(
                arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES),
                1001
            )
        }
    }
    // 🔥 SUPABASE HELPERS
    fun uriToByteArray(uri: Uri): ByteArray {
        return requireContext().contentResolver.openInputStream(uri)?.readBytes()
            ?: throw Exception("File conversion failed")
    }

    suspend fun uploadImageToSupabase(uri: Uri): String {

        val inputStream = requireContext().contentResolver.openInputStream(uri)
            ?: throw Exception("Cannot open image")

        val bytes = inputStream.use { it.readBytes() }   // 🔥 important fix

        val fileName = "img_${System.currentTimeMillis()}.jpg"

        val bucket = SupabaseClient.client.storage.from("images")

        bucket.upload(
            fileName,
            bytes,
            upsert = true
        )

        return bucket.publicUrl(fileName)
    }

    suspend fun uploadPdfToSupabase(uri: Uri): String {

        val inputStream = requireContext().contentResolver.openInputStream(uri)
            ?: throw Exception("Cannot open PDF")

        val bytes = inputStream.use { it.readBytes() }

        val fileName = "pdf_${System.currentTimeMillis()}.pdf"

        val bucket = SupabaseClient.client.storage.from("pdfs")

        bucket.upload(
            fileName,
            bytes,
            upsert = true
        )

        return bucket.publicUrl(fileName)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editingNotice = arguments?.getSerializable("notice_data") as? NoticeModel
        editingNoticeId = arguments?.getString("notice_id")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_create_event, container, false)
        // 🔙 Back button
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Initialize all views AFTER inflation
        btnCultural = view.findViewById(R.id.btnCultural)
        btnWorkshop = view.findViewById(R.id.btnWorkshop)
        btnSports = view.findViewById(R.id.btnSports)

        etTitle = view.findViewById(R.id.etTitle)
        etDescription = view.findViewById(R.id.etDescription)
        etLink = view.findViewById(R.id.etLink)
        btnPublish = view.findViewById(R.id.btnPublish)
        btnUploadPdf = view.findViewById(R.id.btnUploadPdf)
        tvPdfName = view.findViewById(R.id.tvPdfName)
        btnEventDate = view.findViewById(R.id.btnEventDate)
        photoBox1 = view.findViewById(R.id.photoBox1)
        imgEvent1 = view.findViewById(R.id.imgEvent1)
        btnDelete = view.findViewById(R.id.btnDelete)

        smallPhoto1 = view.findViewById<FrameLayout>(R.id.includeSmall1).findViewById(R.id.imgSmall)
        smallPhoto2 = view.findViewById<FrameLayout>(R.id.includeSmall2).findViewById(R.id.imgSmall)
        smallPhoto3 = view.findViewById<FrameLayout>(R.id.includeSmall3).findViewById(R.id.imgSmall)
        smallPhoto4 = view.findViewById<FrameLayout>(R.id.includeSmall4).findViewById(R.id.imgSmall)
        spinnerYear = view.findViewById(R.id.spinnerYear)

        val years = listOf(
            "All Years",
            "First Year (FY)",
            "Second Year (SY)",
            "Third Year (TY)"
        )

        val yearAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            years
        )

        spinnerYear.adapter = yearAdapter

        spinnerYear.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedYear = when (position) {
                    0 -> "All"
                    1 -> "FY"
                    2 -> "SY"
                    3 -> "TY"
                    else -> "All"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        setupTypeButtons()
        setupPdfPicker()
        setupPhotoPickers()
        setupEventDatePicker()
        setupPublish()
        setupDelete()

        // Prefill UI if editing
        editingNotice?.let { notice ->
            etTitle.setText(notice.title)
            etDescription.setText(notice.description)
            etLink.setText(notice.link)
            noticeType = notice.type
            btnPublish.text = "Update Notice"
            when (notice.type) {
                "Cultural" -> highlightSelected(btnCultural)
                "Workshop" -> highlightSelected(btnWorkshop)
                "Sports" -> highlightSelected(btnSports)
            }
            eventDate = notice.eventDate
            if (eventDate != 0L) {
                val cal = Calendar.getInstance()
                cal.timeInMillis = eventDate
                btnEventDate.text =
                    "Date: ${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
            }
            val yearPosition = when (notice.year) {
                "FY" -> 1
                "SY" -> 2
                "TY" -> 3
                else -> 0
            }
            spinnerYear.setSelection(yearPosition)
            notice.pdfUrl?.let { url ->
                if (url.isNotEmpty()) {
                    tvPdfName.text = "PDF selected ✅"
                    pdfUri = Uri.parse(url)
                }
            }

            notice.imageUrls?.let { urls: List<String> ->
                urls.forEachIndexed { index: Int, url: String ->

                    val uri = Uri.parse(url)

                    when (index) {

                        0 -> {
                            Glide.with(requireContext())
                                .load(url)
                                .centerCrop()
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .error(android.R.drawable.ic_delete)
                                .into(imgEvent1)

                            imageUris[0] = uri
                        }

                        1 -> {
                            Glide.with(requireContext())
                                .load(url)
                                .centerCrop()
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(smallPhoto1)

                            imageUris[1] = uri
                        }

                        2 -> {
                            Glide.with(requireContext())
                                .load(url)
                                .centerCrop()
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(smallPhoto2)

                            imageUris[2] = uri
                        }

                        3 -> {
                            Glide.with(requireContext())
                                .load(url)
                                .centerCrop()
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(smallPhoto3)

                            imageUris[3] = uri
                        }

                        4 -> {
                            Glide.with(requireContext())
                                .load(url)
                                .centerCrop()
                                .placeholder(android.R.drawable.ic_menu_gallery)
                                .into(smallPhoto4)

                            imageUris[4] = uri
                        }
                    }
                }
            }
        }

        if (editingNoticeId == null) {
            btnDelete.visibility = View.GONE
        } else {
            btnDelete.visibility = View.VISIBLE
        }
        return view
    }

    private fun setupTypeButtons() {
        btnCultural.setOnClickListener { noticeType = "Cultural"; highlightSelected(btnCultural) }
        btnWorkshop.setOnClickListener { noticeType = "Workshop"; highlightSelected(btnWorkshop) }
        btnSports.setOnClickListener { noticeType = "Sports"; highlightSelected(btnSports) }
    }

    private fun highlightSelected(selected: Button) {
        val defaultColor = requireContext().getColor(R.color.bg_secondary)
        val selectedColor = requireContext().getColor(R.color.primary)
        listOf(btnCultural, btnWorkshop, btnSports).forEach {
            it.setBackgroundColor(defaultColor)
        }
        selected.setBackgroundColor(selectedColor)
    }

    private fun setupPdfPicker() {
        btnUploadPdf.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "application/pdf" }
            startActivityForResult(intent, PICK_PDF)
        }
    }

    private fun setupPhotoPickers() {
        photoBox1.setOnClickListener { pickImage(0) }
        smallPhoto1.setOnClickListener { pickImage(1) }
        smallPhoto2.setOnClickListener { pickImage(2) }
        smallPhoto3.setOnClickListener { pickImage(3) }
        smallPhoto4.setOnClickListener { pickImage(4) }
    }

    private fun pickImage(index: Int) {

        requestImagePermission()   // 🔥 ADD THIS LINE

        selectedPhotoIndex = index
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
        startActivityForResult(intent, PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        if (requestCode == PICK_PDF) {
            pdfUri = data?.data
            tvPdfName.text = "PDF selected ✅"
        }

        if (requestCode == PICK_IMAGE) {
            val uri = data?.data ?: return
            imageUris[selectedPhotoIndex] = uri
            when (selectedPhotoIndex) {
                0 -> Glide.with(requireContext()).load(uri).into(imgEvent1)
                1 -> Glide.with(requireContext()).load(uri).into(smallPhoto1)
                2 -> Glide.with(requireContext()).load(uri).into(smallPhoto2)
                3 -> Glide.with(requireContext()).load(uri).into(smallPhoto3)
                4 -> Glide.with(requireContext()).load(uri).into(smallPhoto4)
            }
        }
    }

    private fun setupEventDatePicker() {
        btnEventDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)
                    eventDate = cal.timeInMillis
                    btnEventDate.text = "Date: $day/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupPublish() {
        btnPublish.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDescription.text.toString().trim()
            val link = etLink.text.toString().trim()
            if (title.isEmpty() || desc.isEmpty()) {
                Toast.makeText(requireContext(), "Title & Description required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (editingNoticeId == null) {
                uploadNotice(title, desc, link)
            } else {
                updateNotice(title, desc, link)
            }
        }
    }

    private fun setupDelete() {
        btnDelete.setOnClickListener { deleteNotice() }
    }

    // 🔥 Supabase upload logic integrated here
    private fun uploadNotice(title: String, desc: String, link: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(uid).get().addOnSuccessListener { userDoc ->
            val teacherName = userDoc.getString("name") ?: "Teacher"
            val teacherDesignation = userDoc.getString("designation") ?: "Professor"
            val department = userDoc.getString("department") ?: "General"
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val pdfUrl = pdfUri?.let { uploadPdfToSupabase(it) } ?: ""
                    uploadImages(title, desc, link, uid, teacherName, teacherDesignation, department, pdfUrl)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            }
        }
    }

    private suspend fun uploadImages(
        title: String,
        desc: String,
        link: String,
        uid: String,
        teacherName: String,
        teacherDesignation: String,
        department: String,
        pdfUrl: String
    ) {
        try {
            val imageUrls = mutableListOf<String>()
            for (uri in imageUris.values) {
                val url = uploadImageToSupabase(uri)
                imageUrls.add(url)
            }
            saveNoticeToFirestore(title, desc, link, uid, teacherName, teacherDesignation, department, pdfUrl, imageUrls)
        } catch (e: Exception) {
            e.printStackTrace()
            android.util.Log.e("UPLOAD_ERROR", e.message.toString())

            Toast.makeText(
                requireContext(),
                "Image upload failed: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun updateNotice(title: String, desc: String, link: String) {
        val noticeId = editingNoticeId ?: return
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(uid).get().addOnSuccessListener { userDoc ->
            val teacherName = userDoc.getString("name") ?: "Teacher"
            val teacherDesignation = userDoc.getString("designation") ?: "Professor"
            val department = userDoc.getString("department") ?: "General"
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val pdfUrl = pdfUri?.let { uploadPdfToSupabase(it) } ?: editingNotice?.pdfUrl ?: ""
                    uploadImagesForUpdate(
                        noticeId,
                        title,
                        desc,
                        link,
                        pdfUrl,
                        uid,
                        teacherName,
                        teacherDesignation,
                        department
                    )
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "PDF update failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun uploadImagesForUpdate(
        noticeId: String,
        title: String,
        desc: String,
        link: String,
        pdfUrl: String,
        uid: String,
        teacherName: String,
        teacherDesignation: String,
        department: String
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val imageUrls = mutableListOf<String>()
                for (uri in imageUris.values) {
                    val url = uploadImageToSupabase(uri)
                    imageUrls.add(url)
                }
                saveUpdatedNotice(
                    noticeId,
                    title,
                    desc,
                    link,
                    pdfUrl,
                    imageUrls,
                    department
                )
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Update image upload failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveNoticeToFirestore(
        title: String,
        desc: String,
        link: String,
        uid: String,
        teacherName: String,
        teacherDesignation: String,
        department: String,
        pdfUrl: String,
        imageUrls: List<String>
    ) {
        val db = FirebaseFirestore.getInstance()
        val noticeMap = hashMapOf(
            "title" to title,
            "description" to desc,
            "type" to noticeType,
            "timestamp" to System.currentTimeMillis(),
            "eventDate" to eventDate,
            "createdBy" to uid,
            "department" to department,
            "year" to selectedYear,
            "createdByName" to teacherName,
            "createdByDesignation" to teacherDesignation,
            "link" to link,
            "pdfUrl" to pdfUrl,
            "imageUrls" to imageUrls,
            "isEvent" to isEvent
        )

        db.collection("notices").add(noticeMap).addOnSuccessListener {
            Toast.makeText(requireContext(), "Notice Published ✅", Toast.LENGTH_SHORT).show()
            sendNotificationToBackend(title, desc)
            clearForm()
            parentFragmentManager.popBackStack()
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Failed to publish", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveUpdatedNotice(
        noticeId: String,
        title: String,
        desc: String,
        link: String,
        pdfUrl: String,
        imageUrls: List<String>,
        department: String
    ) {
        val updateMap = hashMapOf<String, Any>(
            "title" to title,
            "description" to desc,
            "type" to noticeType,
            "link" to link,
            "eventDate" to eventDate,
            "isEvent" to isEvent,
            "pdfUrl" to pdfUrl,
            "imageUrls" to imageUrls,
            "department" to department,
            "year" to selectedYear
        )

        FirebaseFirestore.getInstance().collection("notices").document(noticeId)
            .update(updateMap)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Notice Updated ✅", Toast.LENGTH_SHORT).show()
                sendNotificationToBackend(title, desc)
                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteNotice() {
        val noticeId = editingNoticeId ?: return
        FirebaseFirestore.getInstance().collection("notices")
            .document(noticeId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Notice deleted ✅", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show()
            }
    }

    private fun sendNotificationToBackend(title: String, message: String) {
        val url = "https://cams-backend-h0ql.onrender.com"
        val jsonBody = JSONObject().apply {
            put("title", title)
            put("body", message)
        }

        val request = JsonObjectRequest(com.android.volley.Request.Method.POST, url, jsonBody,
            { response -> }, { error -> })
        Volley.newRequestQueue(requireContext()).add(request)
    }

    private fun clearForm() {
        etTitle.setText("")
        etDescription.setText("")
        etLink.setText("")
        tvPdfName.text = "No file selected"
        pdfUri = null
        imageUris.clear()
        imgEvent1.setImageResource(android.R.drawable.ic_menu_gallery)
        smallPhoto1.setImageResource(android.R.drawable.ic_menu_gallery)
        smallPhoto2.setImageResource(android.R.drawable.ic_menu_gallery)
        smallPhoto3.setImageResource(android.R.drawable.ic_menu_gallery)
        smallPhoto4.setImageResource(android.R.drawable.ic_menu_gallery)
        eventDate = 0L
        btnEventDate.text = "Select Event Date"
    }
}