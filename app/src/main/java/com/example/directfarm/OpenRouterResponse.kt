package com.example.directfarm

data class OpenRouterResponse(
    val choices: List<Choice>
) {
    data class Choice(
        val message: Message
    )
}