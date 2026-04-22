package com.example.cams_clean

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import android.widget.ImageView
import android.util.Log
class NoticeAdapter(
    private val noticeList: List<NoticeModel>,
    private val onItemClick: (NoticeModel) -> Unit
) : RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder>() {

    class NoticeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoticeTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvNoticeDesc)
        val tvType: TextView = itemView.findViewById(R.id.tvNoticeType)
        val imgNotice: ImageView = itemView.findViewById(R.id.imgNotice)
        val tvBy: TextView = itemView.findViewById(R.id.tvNoticeBy)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notice, parent, false)
        return NoticeViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoticeViewHolder, position: Int) {
        val notice = noticeList[position]

        Log.d("IMG_DEBUG", notice.imageUrls.toString())

        holder.tvTitle.text = notice.title
        holder.tvDesc.text = notice.description
        holder.tvType.text = notice.type

        val prefix = notice.createdByDesignation ?: ""

        holder.tvBy.text =
            if (prefix.isNotEmpty())
                "By: $prefix ${notice.createdByName}"
            else
                "By: ${notice.createdByName}"

        holder.itemView.setOnClickListener {
            onItemClick(notice)
        }

        val images = notice.imageUrls

        if (!images.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(images[0])
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.imgNotice)
        } else {
            holder.imgNotice.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    override fun getItemCount(): Int = noticeList.size
}