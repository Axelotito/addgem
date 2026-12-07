package com.example.addgem.presentation.process

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.addgem.domain.model.ProcessResult
import com.example.addgem.domain.model.QuickAction
import com.example.addgem.domain.repository.SettingsRepository
import com.example.addgem.domain.usecase.ProcessTextUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProcessTextViewModel(
    private val settingsRepository: SettingsRepository,
    private val processTextUseCase: ProcessTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcessTextUiState())
    val uiState: StateFlow<ProcessTextUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                _uiState.update { state ->
                    state.copy(
                        hasApiKey = settings.apiKey.isNotBlank(),
                        quickActions = settings.quickActions
                    )
                }
            }
        }
    }

    fun initialize(text: String, isReadOnly: Boolean) {
        _uiState.update {
            it.copy(
                originalText = text,
                isReadOnly = isReadOnly
            )
        }
    }

    fun onActionSelected(action: QuickAction) {
        val currentText = _uiState.value.originalText
        if (currentText.isBlank()) return

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedActionId = action.id,
                    isLoading = true,
                    options = emptyList(),
                    errorMessage = null
                )
            }

            when (val result = processTextUseCase(currentText, action)) {
                is ProcessResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            options = result.options,
                            errorMessage = null
                        )
                    }
                }
                is ProcessResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            options = emptyList(),
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }
}