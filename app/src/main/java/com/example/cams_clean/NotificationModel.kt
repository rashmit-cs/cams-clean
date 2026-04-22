package com.example.cams_clean

import java.io.Serializable

data class NotificationModel(
    val title: String = "",
    val message: String = "",
    val timestamp: Long = 0L
) : Serializable