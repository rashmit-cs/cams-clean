package com.example.cams_clean

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MyPostsAdapter(
    private val list: List<NoticeModel>,
    private val onDelete: (NoticeModel) -> Unit,
    private val onEdit: (NoticeModel) -> Unit
) : RecyclerView.Adapter<MyPostsAdapter.MyPostVH>() {

    inner class MyPostVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvPostTitle)
        val tvType: TextView = view.findViewById(R.id.tvPostType)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeletePost)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditPost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyPostVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_post, parent, false)
        return MyPostVH(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: MyPostVH, position: Int) {
        val item = list[position]

        holder.tvTitle.text = item.title
        holder.tvType.text = item.type

        holder.btnDelete.setOnClickListener { onDelete(item) }

        // ✅ Updated edit click: pass notice + noticeId
        holder.btnEdit.setOnClickListener {
            onEdit(item)
        }
    }
}