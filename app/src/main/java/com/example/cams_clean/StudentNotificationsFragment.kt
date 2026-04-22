package com.example.cams_clean

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class StudentNotificationsFragment :
    Fragment(R.layout.fragment_student_notifications) {

    private lateinit var recycler: RecyclerView
    private lateinit var tvEmpty: TextView

    private val notificationList = mutableListOf<NotificationModel>()
    private lateinit var adapter: NotificationAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recycler = view.findViewById(R.id.recyclerNotifications)
        tvEmpty = view.findViewById(R.id.tvEmptyNotifications)

        adapter = NotificationAdapter(notificationList)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        Log.d("NOTIF", "Fragment Loaded")

        loadNotifications()
    }

    private fun loadNotifications() {

        FirebaseFirestore.getInstance()
            .collection("notifications")
            .get()
            .addOnSuccessListener { value ->

                notificationList.clear()

                for (doc in value) {
                    val notif = doc.toObject(NotificationModel::class.java)
                    notificationList.add(notif)
                }

                Log.d("NOTIF_SIZE", notificationList.size.toString())

                adapter.notifyDataSetChanged()

                tvEmpty.visibility =
                    if (notificationList.isEmpty()) View.VISIBLE else View.GONE
            }
            .addOnFailureListener {
                Log.e("NOTIF_ERROR", it.message.toString())
            }
    }
}