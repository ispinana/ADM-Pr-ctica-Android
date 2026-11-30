package edu.ucam.mangateka.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp


// Estructura común de las pantallas de autenticación
@Composable
fun AuthForm(
    titulo: String,
    estado: AuthUiState,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(
            16.dp,
            Alignment.CenterVertically
        )
    ) {
        Text(
            text = "Mangateka",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        contenido()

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
            Text(text = it)
        }
    }
}

// Campo de texto normal
@Composable
fun AuthTextField(
    valor: String,
    onValueChange: (String) -> Unit,
    etiqueta: String,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(etiqueta) },
        modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        )
    )
}

// Campo de contraseña
@Composable
fun AuthPasswordField(
    valor: String,
    onValueChange: (String) -> Unit,
    etiqueta: String = "Contraseña",
    enabled: Boolean = true
) {
    var visible by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(etiqueta) },
        modifier = Modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth(),
        enabled = enabled,
        singleLine = true,

        visualTransformation = if (visible)
            VisualTransformation.None
        else
            PasswordVisualTransformation(),

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password
        ),

        trailingIcon = {
            TextButton(
                enabled = enabled,
                onClick = { visible = !visible }
            ) {
                Text(if (visible) "Ocultar" else "Ver")
            }
        }
    )
}