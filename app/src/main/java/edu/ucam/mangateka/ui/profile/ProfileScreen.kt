package edu.ucam.mangateka.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.ui.auth.AuthUiState

@Composable
fun ProfileScreen(
    estado: AuthUiState,
    onGuardarNombre: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    onAbrirAjustes: () -> Unit = {}
) {
    val usuario = estado.usuario ?: return
    var nombre by remember(usuario.id, usuario.nombre) { mutableStateOf(usuario.nombre) }
    val colores = MaterialTheme.colorScheme
    val ancho = Modifier.widthIn(max = 460.dp).fillMaxWidth()

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Mi perfil",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.semantics { heading() }
            )
            IconButton(
                onClick = onAbrirAjustes,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Abrir ajustes")
            }
        }
        Surface(
            modifier = ancho,
            shape = MaterialTheme.shapes.extraLarge,
            color = colores.secondaryContainer,
            contentColor = colores.onSecondaryContainer
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = MaterialTheme.shapes.large,
                    color = colores.primaryContainer,
                    contentColor = colores.onPrimaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(usuario.nombre.take(1).uppercase(), style = MaterialTheme.typography.headlineLarge)
                    }
                }
                Text(
                    usuario.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    usuario.rol.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Surface(
            modifier = ancho,
            shape = MaterialTheme.shapes.large,
            color = colores.surface,
            border = BorderStroke(1.dp, colores.outlineVariant)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Información personal",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() }
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de usuario") },
                    enabled = !estado.cargando,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                OutlinedTextField(
                    value = usuario.email,
                    onValueChange = {},
                    label = { Text("Correo electrónico") },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                Button(
                    onClick = { onGuardarNombre(nombre) },
                    enabled = !estado.cargando && nombre.isNotBlank() && nombre.trim() != usuario.nombre,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar cambios")
                }
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp).align(Alignment.CenterHorizontally))
                }
                estado.error?.let { Text(it, color = colores.error) }
                estado.mensaje?.let { Text(it) }
            }
        }

        OutlinedButton(
            onClick = onCerrarSesion,
            enabled = !estado.cargando,
            modifier = ancho,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colores.error)
        ) {
            Text("Cerrar sesión")
        }
    }
}
