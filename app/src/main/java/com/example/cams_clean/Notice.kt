package com.example.cams_clean

data class Notice(
    val title: String = "",
    val description: String = "",
    val type: String = "",
    val createdBy: String = "",
    val createdByName: String? = "",
    val timestamp: Long = 0L
)