package com.example.chatappk

data class RequestModel(
    val requestId: String = "",
    val fromUid: String = "",
    val fromEmail: String = "",
    val toUid: String = "",
    val toEmail: String = "",
    val status: String = "",
    val timestamp: Long = 0L
)
