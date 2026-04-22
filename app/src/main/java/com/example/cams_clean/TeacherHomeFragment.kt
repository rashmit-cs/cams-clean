package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.EditText
import android.widget.ImageButton
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class TeacherHomeFragment : Fragment() {

    private lateinit var recycler: RecyclerView
    private lateinit var tvEmpty: TextView

    // ⭐ SEARCH + FILTER
    private lateinit var etSearchNotice: EditText
    private lateinit var btnFilterNotice: ImageButton

    private val noticeList = mutableListOf<NoticeModel>()
    private val fullList = mutableListOf<NoticeModel>()   // original list

    private lateinit var adapter: NoticeAdapter
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_teacher_home, container, false)

        recycler = view.findViewById(R.id.recyclerNotices)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        // ⭐ INIT SEARCH + FILTER
        etSearchNotice = view.findViewById(R.id.etSearchNotice)
        btnFilterNotice = view.findViewById(R.id.btnFilterNotice)

        adapter = NoticeAdapter(noticeList) { notice ->
            val fragment = NoticeDetailFragment()
            val bundle = Bundle()
            bundle.putSerializable("notice", notice)
            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        // 🔎 SEARCH LOGIC
        etSearchNotice.addTextChangedListener { text ->

            val query = text.toString().lowercase()

            val filtered = fullList.filter {
                it.title.lowercase().contains(query) ||
                        it.type.lowercase().contains(query)
            }

            noticeList.clear()
            noticeList.addAll(filtered)
            adapter.notifyDataSetChanged()
        }

        // 🧰 FILTER BUTTON
        btnFilterNotice.setOnClickListener {

            val options = arrayOf("All", "Cultural", "Workshop", "Sports")

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Filter Notices")
                .setItems(options) { _, which ->

                    val selected = options[which]

                    val filtered = if (selected == "All") {
                        fullList
                    } else {
                        fullList.filter { it.type == selected }
                    }

                    noticeList.clear()
                    noticeList.addAll(filtered)
                    adapter.notifyDataSetChanged()
                }
                .show()
        }

        loadNotices()

        return view
    }

    private fun loadNotices() {

        listenerRegistration = FirebaseFirestore.getInstance()
            .collection("notices")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->

                if (!isAdded) return@addSnapshotListener
                if (error != null) return@addSnapshotListener

                noticeList.clear()
                fullList.clear()

                value?.documents?.forEach { doc ->
                    val notice = doc.toObject(NoticeModel::class.java)

                    notice?.let {
                        noticeList.add(it)
                        fullList.add(it)
                    }
                }

                adapter.notifyDataSetChanged()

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