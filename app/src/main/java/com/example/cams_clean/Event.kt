package com.example.cams_clean

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val createdBy: String = "",
    val timestamp: Long = System.currentTimeMillis()
)