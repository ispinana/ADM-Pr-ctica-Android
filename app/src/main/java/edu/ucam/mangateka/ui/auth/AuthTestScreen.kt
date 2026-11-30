package edu.ucam.mangateka.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import edu.ucam.mangateka.data.repository.AuthRepository
import edu.ucam.mangateka.data.repository.UserRepository

import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun AuthTestScreen() {

    val scope = rememberCoroutineScope()

    val userRepository = remember {
        UserRepository(FirebaseFirestore.getInstance())
    }

    val authRepository = remember {
        AuthRepository(
            FirebaseAuth.getInstance(),
            userRepository
        )
    }

    var mensaje by remember {
        mutableStateOf("Esperando operación")
    }

    var cargando by remember {
        mutableStateOf(false)
    }

    val email = "prueba@example.com"
    val password = "PruebaMangateka123!"

    fun ejecutar(operacion: suspend () -> Unit) {
        cargando = true

        scope.launch {
            try {
                operacion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje = "Error: ${e.message}"
            } finally {
                cargando = false
            }
        }
    }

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

        Text("Pruebas de Firebase")

        Button(
            enabled = !cargando,
            onClick = {
                ejecutar {
                    authRepository.registrar(
                        "Usuario de prueba",
                        email,
                        password
                    )

                    mensaje = "Registro correcto"
                }
            }
        ) {
            Text("Probar registro")
        }

        Button(
            enabled = !cargando,
            onClick = {
                ejecutar {
                    authRepository.iniciarSesion(
                        email,
                        password
                    )

                    mensaje = "Login correcto"
                }
            }
        ) {
            Text("Probar login")
        }

        Button(
            enabled = !cargando,
            onClick = {
                ejecutar {
                    val uid = authRepository.uidActual
                        ?: error("No hay sesión iniciada")

                    val usuario =
                        userRepository.obtener(uid)
                            ?: error("No existe el perfil")

                    mensaje = usuario.toString()
                }
            }
        ) {
            Text("Consultar perfil")
        }

        Button(
            enabled = !cargando,
            onClick = {
                authRepository.cerrarSesion()
                mensaje = "Sesión cerrada"
            }
        ) {
            Text("Cerrar sesión")
        }

        if (cargando) {
            CircularProgressIndicator()
        }

        Text(mensaje)
    }
}