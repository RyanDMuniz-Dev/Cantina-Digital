package com.example.cantinadigital.ui.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cantinadigital.data.repository.AuthRepository
import com.example.cantinadigital.ui.features.settings.model.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true)
            }

            authRepository.getDadosUsuarioLogado()
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(
                            nome = data?.get("nome") as? String ?: "",
                            email = data?.get("email") as? String ?: "",
                            turma = data?.get("turma") as? String ?: "",
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun closeError() {
        _uiState.update {
            it.copy(
                error = null
            )
        }
    }

}