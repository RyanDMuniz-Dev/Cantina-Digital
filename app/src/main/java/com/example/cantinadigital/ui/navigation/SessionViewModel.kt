package com.example.cantinadigital.ui.navigation

import androidx.lifecycle.ViewModel
import com.example.cantinadigital.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Decide a tela inicial do app. A leitura da sessão do Firebase é síncrona,
 * então não precisa de LaunchedEffect nem de tela em branco enquanto "verifica".
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    val startDestination: String =
        if (authRepository.isLoggedIn) Screen.Main.route else Screen.SignUp.route
}
