package com.example.addgem.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class QuickAction(
    val id: String,
    val title: String,
    val prompt: String
)

data class AppSettings(
    val apiKey: String = "",
    val modelName: String = "gemini-2.5-flash",
    val quickActions: List<QuickAction> = emptyList()
)

sealed interface ProcessResult {
    data class Success(val options: List<String>) : ProcessResult
    data class Error(val message: String) : ProcessResult
}