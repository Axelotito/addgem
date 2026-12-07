package com.example.addgem.domain.repository

import com.example.addgem.domain.model.AppSettings
import com.example.addgem.domain.model.ProcessResult
import com.example.addgem.domain.model.QuickAction
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settingsFlow: Flow<AppSettings>
    suspend fun saveApiKey(apiKey: String)
    suspend fun saveModelName(modelName: String)
    suspend fun addAction(title: String, prompt: String)
    suspend fun updateAction(action: QuickAction)
    suspend fun deleteAction(actionId: String)
    suspend fun saveQuickActions(actions: List<QuickAction>)
}

interface GeminiRepository {
    suspend fun generateVariants(
        apiKey: String,
        model: String,
        actionPrompt: String,
        originalText: String
    ): ProcessResult
}