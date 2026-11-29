package com.example.cantinadigital.ui.features.settings.model

data class SettingsUiState(
    val nome: String  = "",
    val email: String = "",
    val turma: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)
