package com.alan.asistenciaqr.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.alan.asistenciaqr.data.repository.AuthRepository
import com.alan.asistenciaqr.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Estado que observa la pantalla de login. */
data class LoginUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val usuario: User? = null
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState(error = "Escribe tu correo y tu contraseña.")
            return
        }
        val usuario = authRepository.login(email, password)
        _uiState.value = if (usuario != null) {
            LoginUiState(usuario = usuario)
        } else {
            LoginUiState(error = "Correo o contraseña incorrectos. Revisa los usuarios de prueba.")
        }
    }

    fun limpiarError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
