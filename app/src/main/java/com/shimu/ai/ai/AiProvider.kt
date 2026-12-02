package com.shimu.ai.ai

data class ChatMessage(val fromUser: Boolean, val text: String)

interface AiProvider {
    suspend fun reply(history: List<ChatMessage>): Result<String>
}
