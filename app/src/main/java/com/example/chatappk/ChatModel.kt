package com.example.chatappk

data class ChatModel(
    var chatId: String = "",
    val users: Map<String, Boolean> = mapOf(), // 🔹 Must be a Map of user IDs
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val timestamp: Long = 0L
)
