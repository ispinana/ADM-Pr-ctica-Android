package edu.ucam.mangateka.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    estado: AuthUiState,
    onLogin: (String, String) -> Unit,
    onIrRegistro: () -> Unit
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    AuthForm(
        titulo = "Iniciar sesión",
        estado = estado
    ) {
        Text("Tu próxima historia te espera.")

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

        // Botón de inicio de sesión
        Button(
            onClick = {
                onLogin(email, password)
            },
            enabled = !estado.cargando,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
        ) {
            Text("Iniciar sesión")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("¿Todavía no tienes cuenta?")

        TextButton(
            onClick = onIrRegistro,
            enabled = !estado.cargando
        ) {
            Text("Crear una cuenta")
        }
    }
}