package edu.ucam.mangateka.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun RegisterScreen(
    estado: AuthUiState,
    onRegister: (String, String, String, String) -> Unit,
    onIrLogin: () -> Unit
) {
    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmarPassword by remember {
        mutableStateOf("")
    }

    AuthForm(
        titulo = "Crear una cuenta",
        estado = estado
    ) {
        // Nombre de usuario
        AuthTextField(
            valor = nombre,
            onValueChange = { nombre = it },
            etiqueta = "Nombre de usuario",
            enabled = !estado.cargando
        )

        // Correo electrónico
        AuthTextField(
            valor = email,
            onValueChange = { email = it },
            etiqueta = "Correo electrónico",
            keyboardType = KeyboardType.Email,
            enabled = !estado.cargando
        )

        // Contraseña
        AuthPasswordField(
            valor = password,
            onValueChange = { password = it },
            enabled = !estado.cargando
        )

        // Confirmación de contraseña
        AuthPasswordField(
            valor = confirmarPassword,
            onValueChange = {
                confirmarPassword = it
            },
            etiqueta = "Confirmar contraseña",
            enabled = !estado.cargando
        )

        // Botón de registro
        Button(
            onClick = {
                onRegister(
                    nombre,
                    email,
                    password,
                    confirmarPassword
                )
            },
            enabled = !estado.cargando,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
        ) {
            Text("Registrarse")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("¿Ya tienes una cuenta?")

        TextButton(
            onClick = onIrLogin,
            enabled = !estado.cargando
        ) {
            Text("Iniciar sesión")
        }
    }
}