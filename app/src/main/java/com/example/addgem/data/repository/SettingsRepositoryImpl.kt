package com.example.addgem.data.repository

import com.example.addgem.data.local.SettingsDataStore
import com.example.addgem.domain.model.AppSettings
import com.example.addgem.domain.model.QuickAction
import com.example.addgem.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class SettingsRepositoryImpl(
    private val dataStore: SettingsDataStore
) : SettingsRepository {

    override val settingsFlow: Flow<AppSettings> = dataStore.settingsFlow

    override suspend fun saveApiKey(apiKey: String) = dataStore.saveApiKey(apiKey)

    override suspend fun saveModelName(modelName: String) = dataStore.saveModelName(modelName)

    override suspend fun saveQuickActions(actions: List<QuickAction>) =
        dataStore.saveQuickActions(actions)

    override suspend fun addAction(title: String, prompt: String) {
        val current = settingsFlow.first().quickActions
        val newAction = QuickAction(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            prompt = prompt.trim()
        )
        dataStore.saveActions(current + newAction)
    }

    override suspend fun updateAction(action: QuickAction) {
        val current = settingsFlow.first().quickActions
        val updated = current.map { if (it.id == action.id) action else it }
        dataStore.saveActions(updated)
    }

    override suspend fun deleteAction(actionId: String) {
        val current = settingsFlow.first().quickActions
        dataStore.saveActions(current.filterNot { it.id == actionId })
    }
}