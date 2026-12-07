package com.example.addgem.presentation.process

import com.example.addgem.domain.model.QuickAction

data class ProcessTextUiState(
    val originalText: String = "",
    val isReadOnly: Boolean = false,
    val hasApiKey: Boolean = true,
    val quickActions: List<QuickAction> = emptyList(),
    val selectedActionId: String? = null,
    val isLoading: Boolean = false,
    val options: List<String> = emptyList(),
    val errorMessage: String? = null
)