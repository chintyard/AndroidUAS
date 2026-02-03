package com.example.uasplanner.data.model

data class ContentPost(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val platform: String = "",
    val scheduledDate: Long = 0L,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)