package com.example.cams_clean

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class TeacherProfileFragment : Fragment() {
    private lateinit var btnSettings: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvRoll: TextView
    private lateinit var tvDepartment: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvContact: TextView
    private lateinit var tvDesignation: TextView
    private lateinit var btnSignOut: Button
    private lateinit var btnUpdateProfile: Button
    private lateinit var btnViewFeedback: Button
    // 🔥 NEW: Profile Image
    private lateinit var profileImage: ImageView
    private var imageUri: Uri? = null
    private val PICK_IMAGE = 301
    private var containerId: Int = 0
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        // ✅ FIRST inflate the view
        val view = inflater.inflate(
            R.layout.fragment_teacher_profile,
            container,
            false
        )
        containerId = arguments?.getInt("containerId") ?: R.id.fragmentContainer
        // ✅ NOW bind btnSettings (FIXED)
        btnSettings = view.findViewById(R.id.btnSettings)
        btnSettings.setOnClickListener {

            val fragment = SettingsFragment()

            val bundle = Bundle()
            bundle.putString("role", "teacher")
            bundle.putInt("containerId", R.id.fragmentContainer)

            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        // 🔗 Bind views
        tvName = view.findViewById(R.id.tvName)
        tvRoll = view.findViewById(R.id.tvRoll)
        tvDepartment = view.findViewById(R.id.tvDepartment)
        tvEmail = view.findViewById(R.id.tvEmail)
        tvContact = view.findViewById(R.id.tvContact)
        tvDesignation = view.findViewById(R.id.tvDesignation)
        btnSignOut = view.findViewById(R.id.btnSignOut)
        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile)
        btnViewFeedback = view.findViewById(R.id.btnViewFeedback)
        // 🔥 Bind Profile Image
        profileImage = view.findViewById(R.id.profileImage)

        profileImage.setOnClickListener {
            openImagePicker()
        }

        loadTeacherProfile()

        btnSignOut.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }

        btnUpdateProfile.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TeacherUpdateProfileFragment())
                .addToBackStack(null)
                .commit()
        }
        btnViewFeedback.setOnClickListener {

            parentFragmentManager.beginTransaction()
                .replace(containerId, TeacherFeedbackFragment())
                .addToBackStack(null)
                .commit()
        }
        return view
    }

    // 🔥 Image Picker
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        startActivityForResult(intent, PICK_IMAGE)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            profileImage.setImageURI(imageUri)
            uploadProfilePhoto()
        }
    }

    // 🔥 Upload to Firebase Storage
    private fun uploadProfilePhoto() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val uri = imageUri ?: return

        val ref = FirebaseStorage.getInstance()
            .reference
            .child("profile_photos/$uid.jpg")

        ref.putFile(uri)
            .continueWithTask { ref.downloadUrl }
            .addOnSuccessListener { downloadUri ->

                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .update("profilePhotoUrl", downloadUri.toString())

                Toast.makeText(requireContext(), "Profile Updated ✅", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Upload Failed ❌", Toast.LENGTH_SHORT).show()
            }
    }

    // 🔥 Load from Firestore
    private fun loadTeacherProfile() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                if (!doc.exists()) return@addOnSuccessListener

                tvName.text = doc.getString("name") ?: "—"
                tvRoll.text = doc.getString("rollNumber") ?: "—"
                tvEmail.text = "Email: ${doc.getString("email") ?: "—"}"
                tvContact.text = doc.getString("contact") ?: "—"
                tvDepartment.text =
                    "Department: ${doc.getString("department") ?: "Not set"}"
                tvDesignation.text =
                    doc.getString("designation") ?: "--"

                // 🔥 Load Profile Photo
                val photoUrl = doc.getString("profilePhotoUrl")
                if (!photoUrl.isNullOrEmpty()) {
                    Glide.with(requireContext())
                        .load(photoUrl)
                        .into(profileImage)
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
            }
    }
}