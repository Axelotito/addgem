package com.example.addgem.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.addgem.domain.model.AppSettings
import com.example.addgem.domain.model.QuickAction
import com.example.addgem.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    fun saveApiConfig(apiKey: String, modelName: String) {
        viewModelScope.launch {
            settingsRepository.saveApiKey(apiKey)
            settingsRepository.saveModelName(modelName)
        }
    }

    fun upsertAction(existingId: String?, title: String, prompt: String) {
        val cleanTitle = title.trim()
        val cleanPrompt = prompt.trim()
        if (cleanTitle.isBlank() || cleanPrompt.isBlank()) return

        viewModelScope.launch {
            val current = settings.value.quickActions.toMutableList()
            if (existingId == null) {
                current.add(
                    QuickAction(
                        id = UUID.randomUUID().toString(),
                        title = cleanTitle,
                        prompt = cleanPrompt
                    )
                )
            } else {
                val index = current.indexOfFirst { it.id == existingId }
                if (index != -1) {
                    current[index] = QuickAction(
                        id = existingId,
                        title = cleanTitle,
                        prompt = cleanPrompt
                    )
                }
            }
            settingsRepository.saveQuickActions(current)
        }
    }

    fun deleteAction(id: String) {
        viewModelScope.launch {
            val updated = settings.value.quickActions.filterNot { it.id == id }
            settingsRepository.saveQuickActions(updated)
        }
    }
}