package edu.ucam.mangateka.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import edu.ucam.mangateka.data.repository.AuthRepository

import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    // Estado privado y modificable
    private val _estado = MutableStateFlow(AuthUiState(inicializando = true))

    // Estado público de solo lectura
    val estado = _estado.asStateFlow()

    init {
        comprobarSesion()
    }


    // ========================================
    // COMPROBAR SESIÓN
    // ========================================
    fun comprobarSesion() {
        ejecutar("No se pudo consultar la sesión") {
            actualizarSesion()
        }
    }


    // ========================================
    // INICIAR SESIÓN
    // ========================================
    fun iniciarSesion(
        email: String,
        password: String
    ) {
        if (_estado.value.cargando ||
            _estado.value.sesionActiva
        ) return

        if (email.isBlank() || password.isBlank()) {
            mostrarError("Completa todos los campos")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            mostrarError("Introduce un correo válido")
            return
        }

        ejecutar("No se pudo iniciar sesión") {
            repository.iniciarSesion(
                email.trim(),
                password
            )

            actualizarSesion("Login correcto")
        }
    }


    // ========================================
    // REGISTRAR USUARIO
    // ========================================
    fun registrar(
        nombre: String,
        email: String,
        password: String,
        confirmarPassword: String
    ) {
        if (_estado.value.cargando ||
            _estado.value.sesionActiva
        ) return

        if (nombre.isBlank() ||
            email.isBlank() ||
            password.isBlank() ||
            confirmarPassword.isBlank()
        ) {
            mostrarError("Completa todos los campos")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            mostrarError("Introduce un correo válido")
            return
        }

        if (password.length < 6) {
            mostrarError(
                "La contraseña debe tener al menos 6 caracteres"
            )
            return
        }

        if (password != confirmarPassword) {
            mostrarError("Las contraseñas no coinciden")
            return
        }

        ejecutar("No se pudo completar el registro") {
            repository.registrar(
                nombre.trim(),
                email.trim(),
                password
            )

            actualizarSesion("Registro correcto")
        }
    }


    // ========================================
    // CERRAR SESIÓN
    // ========================================
    fun cerrarSesion() {
        ejecutar("No se pudo cerrar sesión") {
            repository.cerrarSesion()

            _estado.value = AuthUiState(
                mensaje = "Sesión cerrada"
            )
        }
    }


    // ========================================
    // ACTUALIZAR ESTADO DE SESIÓN
    // ========================================
    private suspend fun actualizarSesion(
        mensaje: String? = null
    ) {
        if (repository.uidActual == null) {
            _estado.value = AuthUiState(
                mensaje = "No hay sesión iniciada"
            )
            return
        }

        val usuario = repository.obtenerPerfilActual()

        _estado.value = AuthUiState(
            sesionActiva = true,
            usuario = usuario,
            perfilPendiente = usuario == null,
            mensaje = if (usuario != null) mensaje else null,
            error = if (usuario == null)
                "La cuenta existe, pero falta su perfil"
            else null
        )
    }


    // ========================================
    // EJECUCIÓN DE OPERACIONES ASÍNCRONAS
    // ========================================
    private fun ejecutar(
        errorPorDefecto: String,
        operacion: suspend () -> Unit
    ) {
        if (_estado.value.cargando) return

        _estado.value = _estado.value.copy(
            cargando = true,
            error = null,
            mensaje = null
        )

        viewModelScope.launch {
            try {
                operacion()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                val mensajeError = when (e) {
                    is FirebaseAuthUserCollisionException ->
                        "El correo ya está registrado"

                    is FirebaseAuthWeakPasswordException ->
                        "La contraseña no es suficientemente segura"

                    is FirebaseAuthInvalidCredentialsException ->
                        "Correo o contraseña incorrectos"

                    else -> errorPorDefecto
                }

                val uidActual = repository.uidActual

                val usuarioAnterior = _estado.value.usuario
                    ?.takeIf { it.id == uidActual }

                _estado.value = AuthUiState(
                    sesionActiva = uidActual != null,
                    usuario = usuarioAnterior,
                    error = mensajeError
                )

            } finally {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    inicializando = false
                )
            }
        }
    }


    // ========================================
    // GESTIÓN DE MENSAJES
    // ========================================
    private fun mostrarError(mensaje: String) {
        _estado.value = _estado.value.copy(
            error = mensaje,
            mensaje = null
        )
    }

    fun limpiarMensajes() {
        if (_estado.value.cargando) return

        _estado.value = _estado.value.copy(
            error = null,
            mensaje = null
        )
    }


    // ========================================
    // ACTUALIZAR PERFIL
    // ========================================
    fun actualizarNombre(nombre: String) {

        if (_estado.value.cargando) return

        val usuario = _estado.value.usuario ?: return

        val nombreLimpio = nombre.trim()

        if (nombreLimpio.isBlank()) {
            mostrarError("El nombre no puede estar vacío")
            return
        }

        if (nombreLimpio == usuario.nombre) {
            return
        }

        ejecutar("No se pudo actualizar el perfil") {

            repository.actualizarNombre(nombreLimpio)

            _estado.value = _estado.value.copy(
                usuario = usuario.copy(
                    nombre = nombreLimpio
                ),
                mensaje = "Perfil actualizado correctamente"
            )
        }
    }
}