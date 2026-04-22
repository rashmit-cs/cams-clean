package com.example.cams_clean

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import android.app.AlertDialog
class TeacherFeedbackFragment : Fragment() {

    private lateinit var containerLayout: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        // 🔷 MAIN PARENT
        val parent = LinearLayout(requireContext())
        parent.orientation = LinearLayout.VERTICAL
        parent.setBackgroundColor(Color.parseColor("#F5F7FA"))

        // 🔷 TOP BAR
        val topBar = LinearLayout(requireContext())
        topBar.orientation = LinearLayout.HORIZONTAL
        topBar.setBackgroundColor(Color.parseColor("#1B365D"))
        topBar.setPadding(30, 30, 30, 30)
        topBar.gravity = Gravity.CENTER_VERTICAL

        // 🔙 BACK BUTTON (ICON)
        val btnBack = ImageView(requireContext())
        btnBack.setImageResource(R.drawable.ic_arrow_back)
        btnBack.setColorFilter(Color.WHITE)

        val backParams = LinearLayout.LayoutParams(60, 60)
        btnBack.layoutParams = backParams

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 🏷 TITLE
        val title = TextView(requireContext())
        title.text = "Feedback & Bugs"
        title.setTextColor(Color.WHITE)
        title.textSize = 18f
        title.setPadding(30, 0, 0, 0)

        topBar.addView(btnBack)
        topBar.addView(title)

        // 📜 SCROLL VIEW
        val scroll = ScrollView(requireContext())

        val content = LinearLayout(requireContext())
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(20, 20, 20, 20)

        containerLayout = content

        scroll.addView(content)

        // 🧩 ADD TO PARENT
        parent.addView(topBar)
        parent.addView(scroll)

        // 🔥 LOAD DATA
        loadFeedbacks()

        return parent
    }

    private fun loadFeedbacks() {

        FirebaseFirestore.getInstance()
            .collection("feedbacks")
            .get()
            .addOnSuccessListener { docs ->

                containerLayout.removeAllViews()

                // ❗ EMPTY STATE
                if (docs.isEmpty) {
                    val empty = TextView(requireContext())
                    empty.text = "No feedback available"
                    empty.textSize = 16f
                    empty.setTextColor(Color.DKGRAY)
                    empty.setPadding(20, 20, 20, 20)
                    containerLayout.addView(empty)
                    return@addOnSuccessListener
                }

                for (doc in docs) {

                    val message = doc.getString("message") ?: ""
                    val type = doc.getString("type") ?: ""
                    val email = doc.getString("userEmail") ?: ""
                    val name = doc.getString("userName") ?: "Unknown"

                    // 🔳 CARD LAYOUT
                    val cardLayout = LinearLayout(requireContext())
                    cardLayout.orientation = LinearLayout.VERTICAL
                    cardLayout.setPadding(30, 30, 30, 30)
                    cardLayout.setBackgroundColor(Color.WHITE)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 25)
                    cardLayout.layoutParams = params

                    // 📄 TEXT CONTENT
                    val tv = TextView(requireContext())
                    tv.text = """
👤 $name
📧 $email
🏷 Type: $type

💬 $message
                    """.trimIndent()

                    tv.setTextColor(Color.BLACK)
                    tv.textSize = 15f

                    // 🗑 DELETE BUTTON
                    val btnDelete = TextView(requireContext())
                    btnDelete.text = "🗑 Delete"
                    btnDelete.setTextColor(Color.RED)
                    btnDelete.textSize = 14f
                    btnDelete.setPadding(0, 20, 0, 0)

                    btnDelete.setOnClickListener {

                        AlertDialog.Builder(requireContext())
                            .setTitle("Delete Feedback")
                            .setMessage("Are you sure you want to delete this?")
                            .setPositiveButton("Yes") { dialog, which ->

                                FirebaseFirestore.getInstance()
                                    .collection("feedbacks")
                                    .document(doc.id)
                                    .delete()
                                    .addOnSuccessListener {
                                        containerLayout.removeView(cardLayout)
                                    }
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }

                    // ➕ ADD VIEWS
                    cardLayout.addView(tv)
                    cardLayout.addView(btnDelete)

                    containerLayout.addView(cardLayout)
                }
            }
    }
}