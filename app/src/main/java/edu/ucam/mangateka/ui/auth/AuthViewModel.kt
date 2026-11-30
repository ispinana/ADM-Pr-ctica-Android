package edu.ucam.mangateka.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.ucam.mangateka.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(
        AuthUiState(
            autenticado = repository.uidActual != null
        )
    )

    val estado = _estado.asStateFlow()

    fun iniciarSesion(
        email: String,
        password: String
    ) {
        if (email.isBlank() || password.isBlank()) {
            _estado.value = AuthUiState(
                error = "Completa todos los campos"
            )
            return
        }

        viewModelScope.launch {
            _estado.value = AuthUiState(cargando = true)

            try {
                repository.iniciarSesion(email, password)

                _estado.value = AuthUiState(
                    autenticado = true
                )
            } catch (e: Exception) {
                _estado.value = AuthUiState(
                    error = "No se pudo iniciar sesión"
                )
            }
        }
    }
}