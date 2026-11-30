package edu.ucam.mangateka.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import edu.ucam.mangateka.ui.auth.AuthUiState

@Composable
fun ProfileScreen(
    estado: AuthUiState,
    onGuardarNombre: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {

    val usuario = estado.usuario ?: return

    var nombre by remember(usuario.id, usuario.nombre) {
        mutableStateOf(usuario.nombre)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(16.dp)

    ) {

        // Título
        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Avatar provisional con la inicial del usuario
        Surface(
            modifier = Modifier.size(100.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = usuario.nombre
                        .take(1)
                        .uppercase(),

                    style = MaterialTheme.typography.displaySmall,

                    color = MaterialTheme.colorScheme
                        .onPrimaryContainer
                )
            }
        }

        // Información del usuario
        Text(
            text = usuario.nombre,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = usuario.email,
            style = MaterialTheme.typography.bodyMedium
        )

        AssistChip(
            onClick = {},
            enabled = false,
            label = {
                Text(
                    usuario.rol.replaceFirstChar {
                        it.uppercase()
                    }
                )
            }
        )

        HorizontalDivider()

        // Edición de perfil
        Text(
            text = "Información personal",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = {
                Text("Nombre de usuario")
            },
            enabled = !estado.cargando,
            singleLine = true,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
        )

        // Correo electrónico de solo lectura
        OutlinedTextField(
            value = usuario.email,
            onValueChange = {},
            label = {
                Text("Correo electrónico")
            },
            readOnly = true,
            singleLine = true,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
        )

        Button(
            onClick = {
                onGuardarNombre(nombre)
            },
            enabled = !estado.cargando &&
                    nombre.isNotBlank() &&
                    nombre.trim() != usuario.nombre,

            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
        ) {
            Text("Guardar cambios")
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

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider()

        // Cierre de sesión
        OutlinedButton(
            onClick = onCerrarSesion,
            enabled = !estado.cargando,

            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(),

            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Cerrar sesión")
        }
    }
}