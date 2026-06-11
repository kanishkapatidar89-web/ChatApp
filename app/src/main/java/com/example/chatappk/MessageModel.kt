package com.example.chatappk

data class MessageModel(
    val senderId: String = "",
    val message: String = "",
    val timestamp: Long = 0L
)
