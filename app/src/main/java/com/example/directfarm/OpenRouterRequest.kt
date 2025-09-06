package com.example.directfarm

data class OpenRouterRequest(
    val model: String,
    val messages: List<Message>
)