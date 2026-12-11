package edu.ucam.mangateka.ui.advanced

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.ui.theme.MangatekaTheme
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import edu.ucam.mangateka.ui.settings.SettingsViewModel

@Composable
fun AdvancedFeaturesRoute(
    onBack: () -> Unit,
    viewModel: AdvancedViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val estado by viewModel.estado.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    var mensaje by remember { mutableStateOf<String?>(null) }

    val scannerOptions = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
    }
    val scanner = remember(context) { GmsBarcodeScanning.getClient(context, scannerOptions) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        mensaje = if (concedido && ReadingNotificationHelper.showTestReminder(context)) {
            "Notificación de prueba enviada."
        } else {
            "No se pudo enviar la notificación; revisa el permiso de avisos."
        }
    }

    DisposableEffect(viewModel) {
        viewModel.iniciarSensores()
        onDispose { viewModel.detenerSensores() }
    }

    val iniciarEscaneo: () -> Unit = {
        mensaje = "Abriendo el escáner QR…"
        scanner.startScan()
            .addOnSuccessListener { codigo ->
                mensaje = codigo.rawValue?.let { "QR leído: ${it.take(160)}" }
                    ?: "El código QR no contiene texto legible."
            }
            .addOnCanceledListener {
                mensaje = "Escaneo cancelado."
            }
            .addOnFailureListener {
                mensaje = "No se pudo abrir el escáner. Comprueba Google Play services."
            }
    }

    val enviarNotificacion: () -> Unit = {
        if (!settings.notificationsEnabled) {
            mensaje = "Activa las notificaciones en Ajustes generales para continuar."
        } else if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            mensaje = if (ReadingNotificationHelper.showTestReminder(context)) {
                "Notificación de prueba enviada."
            } else {
                "Las notificaciones están desactivadas para Mangateka."
            }
        }
    }

    AdvancedFeaturesScreen(
        estado = estado,
        mensaje = mensaje,
        onBack = onBack,
        onCameraClick = iniciarEscaneo,
        onNotificationsClick = enviarNotificacion
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedFeaturesScreen(
    estado: AdvancedUiState = AdvancedUiState(cargando = false),
    mensaje: String? = null,
    onBack: () -> Unit,
    onCameraClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Funcionalidades avanzadas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Herramientas del dispositivo y estadísticas de lectura.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { ReadingStatisticsCard(estado) }
            item { DeviceSensorsCard(estado) }

            if (mensaje != null) {
                item {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item { AdvancedFeatureCard(
                title = "Escanear codigo QR",
                description = "Accede a la cámara para escanear el codigo QR.",
                buttonLabel = "Abrir cámara",
                onClick = onCameraClick,
                icon = { Icon(Icons.Default.CameraAlt, contentDescription = null) }
            ) }

            item { AdvancedFeatureCard(
                title = "Notificaciones",
                description = "Solicita permiso y envía un recordatorio de prueba.",
                buttonLabel = "Enviar aviso de prueba",
                onClick = onNotificationsClick,
                icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) }
            ) }

        }
    }
}

@Composable
private fun ReadingStatisticsCard(estado: AdvancedUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Estadísticas de lectura", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatisticValue("Obras", estado.totalMangas)
                StatisticValue("Capítulos", estado.capitulosLeidos)
                StatisticValue("Completadas", estado.mangasCompletados)
            }
            if (estado.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (estado.progresoReciente.isEmpty()) {
                Text(
                    "Tu progreso aparecerá aquí cuando registres lecturas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("Progreso reciente", style = MaterialTheme.typography.titleSmall)
                estado.progresoReciente.forEach { progreso ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(progreso.titulo, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        LinearProgressIndicator(
                            progress = { progreso.porcentaje },
                            modifier = Modifier.fillMaxWidth(),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticValue(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DeviceSensorsCard(estado: AdvancedUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sensores del dispositivo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                if (estado.sensorLuzDisponible) "Luz: ${estado.iluminacionLux?.let { "%.1f lx".format(it) } ?: "midiendo…"}"
                else "Sensor de luz no disponible",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                if (estado.acelerometroDisponible) "Acelerómetro: ${estado.aceleracion?.let { "%.2f m/s²".format(it) } ?: "midiendo…"}"
                else "Acelerómetro no disponible",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun AdvancedFeatureCard(
    title: String,
    description: String,
    buttonLabel: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onClick, modifier = Modifier.padding(top = 8.dp)) {
                    Text(buttonLabel)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AdvancedFeaturesScreenPreview() {
    MangatekaTheme {
        AdvancedFeaturesScreen(
            estado = AdvancedUiState(
                cargando = false,
                totalMangas = 8,
                capitulosLeidos = 126,
                mangasCompletados = 2,
                progresoReciente = listOf(
                    ReadingProgress("Manga de ejemplo", 0.68f),
                    ReadingProgress("Otra lectura", 0.34f)
                ),
                sensorLuzDisponible = true,
                iluminacionLux = 245f,
                acelerometroDisponible = true,
                aceleracion = 9.81f
            ),
            onBack = {},
            onCameraClick = {},
            onNotificationsClick = {}
        )
    }
}
