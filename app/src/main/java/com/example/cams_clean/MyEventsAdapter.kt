package com.example.cams_clean

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MyEventsAdapter(
    private val list: List<NoticeModel>
) : RecyclerView.Adapter<MyEventsAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvNoticeTitle)
        val desc: TextView = view.findViewById(R.id.tvNoticeDesc)
        val type: TextView = view.findViewById(R.id.tvNoticeType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notice, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val n = list[position]
        holder.title.text = n.title
        holder.desc.text = n.description
        holder.type.text = n.type
    }

    override fun getItemCount(): Int = list.size
}