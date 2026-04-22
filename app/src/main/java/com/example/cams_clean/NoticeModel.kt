package com.example.cams_clean

import java.io.Serializable

data class NoticeModel(
    var id: String = "",   // ⭐ ADD THIS
    var title: String = "",
    var description: String = "",
    var type: String = "",
    var timestamp: Long = 0L,
    var createdBy: String = "",
    var createdByName: String = "",
    var createdByEmpId: String = "",
    var isEvent: Boolean = false,
    var link: String = "",
    var pdfUrl: String = "",
    var eventDate: Long = 0L,  // ⭐ keep this
    var imageUrls: List<String>? = null, // ⭐ future-safe
    var createdByDesignation: String = "",
    val department: String? = null,
    val year: String? = null
) : Serializable