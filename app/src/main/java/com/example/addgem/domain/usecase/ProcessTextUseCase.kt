package com.example.addgem.domain.usecase

import com.example.addgem.domain.model.ProcessResult
import com.example.addgem.domain.model.QuickAction
import com.example.addgem.domain.repository.GeminiRepository
import com.example.addgem.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

class ProcessTextUseCase(
    private val settingsRepository: SettingsRepository,
    private val geminiRepository: GeminiRepository
) {
    suspend operator fun invoke(
        originalText: String,
        action: QuickAction
    ): ProcessResult {
        val settings = settingsRepository.settingsFlow.first()

        if (settings.apiKey.isBlank()) {
            return ProcessResult.Error("Falta configurar tu API Key en Ajustes.")
        }
        if (settings.modelName.isBlank()) {
            return ProcessResult.Error("Configura un nombre de modelo válido en Ajustes.")
        }

        return geminiRepository.generateVariants(
            apiKey = settings.apiKey,
            model = settings.modelName,
            actionPrompt = action.prompt,
            originalText = originalText
        )
    }
}