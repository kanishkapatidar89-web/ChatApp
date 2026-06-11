package com.example.chatappk

data class UserModel(
    var chatId: String = "",
    val users: Map<String, Boolean> = mapOf(),
    val lastMessage: String = ""
)

