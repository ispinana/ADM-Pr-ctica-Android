package edu.ucam.mangateka.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import edu.ucam.mangateka.data.repository.AuthRepository
import edu.ucam.mangateka.data.repository.UserRepository

@Composable
fun AuthTestScreen() {

    // Creación provisional del ViewModel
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

    // Observar el estado del ViewModel
    val estado by authViewModel.estado.collectAsState()

    // Datos ficticios de prueba
    val nombre = "Usuario de prueba"
    val email = "prueba@example.com"
    val password = "PruebaMangateka123!"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(
            16.dp,
            Alignment.CenterVertically
        )
    ) {

        Text("Pruebas de AuthViewModel")

        Button(
            enabled = !estado.cargando && !estado.sesionActiva,
            onClick = {
                authViewModel.registrar(
                    nombre,
                    email,
                    password,
                    password
                )
            }
        ) {
            Text("Probar registro")
        }

        Button(
            enabled = !estado.cargando && !estado.sesionActiva,
            onClick = {
                authViewModel.iniciarSesion(
                    email,
                    password
                )
            }
        ) {
            Text("Probar login")
        }

        Button(
            enabled = !estado.cargando,
            onClick = {
                authViewModel.comprobarSesion()
            }
        ) {
            Text("Consultar perfil")
        }

        Button(
            enabled = !estado.cargando && estado.sesionActiva,
            onClick = {
                authViewModel.cerrarSesion()
            }
        ) {
            Text("Cerrar sesión")
        }

        if (estado.cargando) {
            CircularProgressIndicator()
        }

        estado.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        estado.mensaje?.let {
            Text(it)
        }

        estado.usuario?.let { usuario ->
            Text("Nombre: ${usuario.nombre}")
            Text("Email: ${usuario.email}")
            Text("Rol: ${usuario.rol}")
        }

        Text("Sesión activa: ${estado.sesionActiva}")
        Text("Autenticado: ${estado.autenticado}")
        Text("Perfil pendiente: ${estado.perfilPendiente}")
    }
}