package edu.ucam.mangateka.ui.auth

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import edu.ucam.mangateka.data.repository.AuthRepository
import edu.ucam.mangateka.data.repository.UserRepository

import edu.ucam.mangateka.HomeScreen
import edu.ucam.mangateka.ui.profile.ProfileScreen

@Composable
fun AuthTestScreen() {

    // Creación del ViewModel mediante una fábrica
    val authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val userRepository = UserRepository(
                    FirebaseFirestore.getInstance()
                )

                val authRepository = AuthRepository(
                    FirebaseAuth.getInstance(),
                    userRepository
                )

                AuthViewModel(authRepository)
            }
        }
    )

    // Estado compartido entre las pantallas
    val estado by authViewModel.estado.collectAsState()

    // Control provisional de navegación
    var mostrarRegistro by rememberSaveable {
        mutableStateOf(false)
    }

    when {

        // USUARIO AUTENTICADO
        estado.autenticado -> {

            HomeScreen(
                contenidoPerfil = {

                    ProfileScreen(
                        estado = estado,

                        onGuardarNombre = { nombre ->
                            authViewModel.actualizarNombre(nombre)
                        },

                        onCerrarSesion = {
                            mostrarRegistro = false
                            authViewModel.cerrarSesion()
                        }
                    )
                }
            )
        }

        // SESIÓN ACTIVA SIN PERFIL DISPONIBLE
        estado.sesionActiva -> {

            AuthForm(
                titulo = "Perfil no disponible",
                estado = estado
            ) {
                Text(
                    if (estado.perfilPendiente)
                        "La cuenta todavía no tiene perfil."
                    else
                        "No se ha podido recuperar el perfil."
                )

                Button(
                    enabled = !estado.cargando,
                    onClick = {
                        authViewModel.comprobarSesion()
                    }
                ) {
                    Text("Volver a intentar")
                }

                TextButton(
                    enabled = !estado.cargando,
                    onClick = {
                        mostrarRegistro = false
                        authViewModel.cerrarSesion()
                    }
                ) {
                    Text("Cerrar sesión")
                }
            }
        }

        // PANTALLA DE REGISTRO
        mostrarRegistro -> {

            RegisterScreen(
                estado = estado,

                onRegister = {
                        nombre,
                        email,
                        password,
                        confirmarPassword ->

                    authViewModel.registrar(
                        nombre,
                        email,
                        password,
                        confirmarPassword
                    )
                },

                onIrLogin = {
                    authViewModel.limpiarMensajes()
                    mostrarRegistro = false
                }
            )
        }

        // PANTALLA DE LOGIN
        else -> {

            LoginScreen(
                estado = estado,

                onLogin = { email, password ->
                    authViewModel.iniciarSesion(
                        email,
                        password
                    )
                },

                onIrRegistro = {
                    authViewModel.limpiarMensajes()
                    mostrarRegistro = true
                }
            )
        }
    }
}