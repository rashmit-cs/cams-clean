package com.example.cams_clean

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.FirebaseFirestoreException

class MyPostsFragment : Fragment() {

    private lateinit var recycler: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var btnGenerateReport: Button

    // ⭐ NEW
    private lateinit var etSearchPost: EditText
    private lateinit var btnFilterPost: ImageButton

    private lateinit var adapter: MyPostsAdapter

    private val postList = mutableListOf<NoticeModel>()
    private val fullList = mutableListOf<NoticeModel>()   // ⭐ original list

    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_teacher_posts,
            container,
            false
        )

        recycler = view.findViewById(R.id.recyclerMyPosts)
        tvEmpty = view.findViewById(R.id.tvMyPostsEmpty)
        btnGenerateReport = view.findViewById(R.id.btnGenerateReport)

        // ⭐ INIT SEARCH + FILTER
        etSearchPost = view.findViewById(R.id.etSearchPost)
        btnFilterPost = view.findViewById(R.id.btnFilterPost)

        adapter = MyPostsAdapter(
            postList,
            onDelete = { deletePost(it) },
            onEdit = { editPost(it) }
        )

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        // ⭐ SEARCH LOGIC
        etSearchPost.addTextChangedListener { text ->

            val query = text.toString().lowercase()

            val filtered = fullList.filter {
                it.title.lowercase().contains(query) ||
                        it.type.lowercase().contains(query)
            }

            postList.clear()
            postList.addAll(filtered)
            adapter.notifyDataSetChanged()
        }

        // ⭐ FILTER BUTTON
        btnFilterPost.setOnClickListener {

            val options = arrayOf("All", "Cultural", "Workshop", "Sports")

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Filter Activities")
                .setItems(options) { _, which ->

                    val selected = options[which]

                    val filtered = if (selected == "All") {
                        fullList
                    } else {
                        fullList.filter { it.type == selected }
                    }

                    postList.clear()
                    postList.addAll(filtered)
                    adapter.notifyDataSetChanged()
                }
                .show()
        }

        // ⭐ OPEN REPORT SCREEN
        btnGenerateReport.setOnClickListener {

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, GenerateReportFragment())
                .addToBackStack(null)
                .commit()
        }

        loadMyPosts()

        return view
    }

    // ✅ LOAD TEACHER POSTS
    private fun loadMyPosts() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        listenerRegistration = FirebaseFirestore.getInstance()
            .collection("notices")
            .whereEqualTo("createdBy", uid)
            .addSnapshotListener { value: QuerySnapshot?, error: FirebaseFirestoreException? ->

                if (!isAdded) return@addSnapshotListener

                if (error != null) {
                    Log.e("MY_POSTS", "Firestore error", error)
                    return@addSnapshotListener
                }

                postList.clear()
                fullList.clear()

                value?.documents?.forEach { doc ->

                    val notice = doc.toObject(NoticeModel::class.java)

                    if (notice != null) {
                        notice.id = doc.id
                        postList.add(notice)
                        fullList.add(notice)
                    }
                }

                adapter.notifyDataSetChanged()

                tvEmpty.visibility =
                    if (postList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    // ✅ DELETE
    private fun deletePost(notice: NoticeModel) {

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Notice")
            .setMessage("Are you sure you want to delete this post?")
            .setPositiveButton("Delete") { _, _ ->

                FirebaseFirestore.getInstance()
                    .collection("notices")
                    .document(notice.id)
                    .delete()
                    .addOnSuccessListener {

                        // ✅ REMOVE FROM UI INSTANTLY
                        postList.remove(notice)
                        fullList.remove(notice)
                        adapter.notifyDataSetChanged()

                        android.widget.Toast.makeText(
                            requireContext(),
                            "Deleted successfully",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener {
                        android.widget.Toast.makeText(
                            requireContext(),
                            "Delete failed: ${it.message}",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ✅ EDIT
    private fun editPost(notice: NoticeModel) {

        val fragment = CreateEventFragment()

        val bundle = Bundle()
        bundle.putSerializable("notice_data", notice)
        bundle.putString("notice_id", notice.id)

        fragment.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}
