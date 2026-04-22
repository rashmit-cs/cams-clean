package com.example.cams_clean

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
class StudentHomeFragment : Fragment() {

    private lateinit var recycler: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var etSearchNotice: EditText
    private lateinit var btnFilterNotice: ImageButton

    private val noticeList = mutableListOf<NoticeModel>()
    private val fullList = mutableListOf<NoticeModel>()
    private var currentFilter = "All"

    private lateinit var adapter: NoticeAdapter
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_student_home, container, false)

        recycler = view.findViewById(R.id.recyclerStudentNotices)
        tvEmpty = view.findViewById(R.id.tvStudentEmpty)
        etSearchNotice = view.findViewById(R.id.etSearchNotice)
        btnFilterNotice = view.findViewById(R.id.btnFilterNotice)

        adapter = NoticeAdapter(noticeList) { notice ->
            val fragment = NoticeDetailFragment()
            val bundle = Bundle()
            bundle.putSerializable("notice", notice)
            fragment.arguments = bundle
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerStudent, fragment)
                .addToBackStack(null)
                .commit()
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        setupSearch()
        setupFilter()
        loadNotices()

        return view
    }
    override fun onStart() {
        super.onStart()

        // Subscribe this student to the "all_students" topic
        FirebaseMessaging.getInstance().subscribeToTopic("all_students")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("STUDENT_HOME", "Subscribed to all_students topic ✅")
                } else {
                    Log.e("STUDENT_HOME", "Subscription failed ❌", task.exception)
                }
            }
    }
    private fun setupSearch() {
        etSearchNotice.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                applySearchAndFilter(s.toString())
            }
        })
    }

    private fun setupFilter() {
        btnFilterNotice.setOnClickListener {
            val options = arrayOf("All", "Cultural", "Workshop", "Sports")
            AlertDialog.Builder(requireContext())
                .setTitle("Filter Activities")
                .setItems(options) { _, which ->
                    currentFilter = options[which]
                    applySearchAndFilter(etSearchNotice.text.toString())
                }
                .show()
        }
    }

    private fun applySearchAndFilter(query: String) {
        val lowerQuery = query.lowercase()

        val filtered = fullList.filter { notice ->
            val matchesSearch = notice.title.lowercase().contains(lowerQuery) ||
                    notice.type.lowercase().contains(lowerQuery)

            val matchesFilter = (currentFilter == "All" || notice.type == currentFilter)

            matchesSearch && matchesFilter
        }

        noticeList.clear()
        noticeList.addAll(filtered)
        adapter.notifyDataSetChanged()

        tvEmpty.visibility = if (noticeList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadNotices() {

        listenerRegistration = FirebaseFirestore.getInstance()
            .collection("notices")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->

                if (!isAdded) return@addSnapshotListener

                if (error != null) {
                    Log.e("STUDENT_HOME", "Firestore error", error)
                    return@addSnapshotListener
                }

                if (value == null || value.isEmpty) {
                    tvEmpty.visibility = View.VISIBLE
                    return@addSnapshotListener
                }

                noticeList.clear()

                for (doc in value.documents) {
                    val notice = doc.toObject(NoticeModel::class.java)
                    notice?.let { noticeList.add(it) }
                }

                fullList.clear()
                fullList.addAll(noticeList)

                applySearchAndFilter(etSearchNotice.text.toString())

                tvEmpty.visibility =
                    if (noticeList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}