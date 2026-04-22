package com.example.cams_clean

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StudentEventsFragment : Fragment(R.layout.fragment_student_events) {

    private lateinit var tabUpcoming: TextView
    private lateinit var tabPast: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var emptyState: LinearLayout

    private val eventList = mutableListOf<NoticeModel>()
    private lateinit var adapter: MyEventsAdapter

    private var showUpcoming = true

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tabUpcoming = view.findViewById(R.id.tabUpcoming)
        tabPast = view.findViewById(R.id.tabPast)
        recycler = view.findViewById(R.id.recyclerMyEvents)
        emptyState = view.findViewById(R.id.emptyState)

        adapter = MyEventsAdapter(eventList)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        setupTabs()
        loadMyEvents()
    }

    // ✅ TAB SWITCH
    private fun setupTabs() {

        tabUpcoming.setOnClickListener {
            showUpcoming = true
            updateTabUI()
            loadMyEvents()
        }

        tabPast.setOnClickListener {
            showUpcoming = false
            updateTabUI()
            loadMyEvents()
        }

        updateTabUI()
    }

    // ✅ TAB UI COLOR SWITCH
    private fun updateTabUI() {

        if (showUpcoming) {
            tabUpcoming.setBackgroundColor(Color.parseColor("#1B365D"))
            tabUpcoming.setTextColor(Color.WHITE)

            tabPast.setBackgroundColor(Color.TRANSPARENT)
            tabPast.setTextColor(Color.parseColor("#1B365D"))
        } else {
            tabPast.setBackgroundColor(Color.parseColor("#1B365D"))
            tabPast.setTextColor(Color.WHITE)

            tabUpcoming.setBackgroundColor(Color.TRANSPARENT)
            tabUpcoming.setTextColor(Color.parseColor("#1B365D"))
        }
    }

    // ✅ LOAD REGISTERED EVENTS
    private fun loadMyEvents() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("event_registrations")
            .whereEqualTo("studentUid", uid)
            .get()
            .addOnSuccessListener { regDocs ->

                if (regDocs.isEmpty) {
                    eventList.clear()
                    adapter.notifyDataSetChanged()
                    emptyState.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                val noticeIds = regDocs.documents.mapNotNull {
                    it.getLong("noticeId")
                }

                FirebaseFirestore.getInstance()
                    .collection("notices")
                    .get()
                    .addOnSuccessListener { noticeDocs ->

                        eventList.clear()

                        val now = System.currentTimeMillis()

                        noticeDocs.documents.forEach { doc ->
                            val notice = doc.toObject(NoticeModel::class.java) ?: return@forEach

                            if (noticeIds.contains(notice.timestamp)) {

                                val isPastEvent = notice.timestamp < now

                                if (showUpcoming && !isPastEvent) {
                                    eventList.add(notice)
                                }

                                if (!showUpcoming && isPastEvent) {
                                    eventList.add(notice)
                                }
                            }
                        }

                        adapter.notifyDataSetChanged()
                        emptyState.visibility =
                            if (eventList.isEmpty()) View.VISIBLE else View.GONE
                    }
            }
    }
}