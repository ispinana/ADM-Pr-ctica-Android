package edu.ucam.mangateka.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import edu.ucam.mangateka.ui.catalog.DetalleCatalogoScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat

@Composable
fun MangaDetailScreen(
    onVolver: () -> Unit,
    viewModel: MangaDetailViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    DetalleCatalogoScreen(
        estado = estado,
        volver = onVolver,
        reintentar = viewModel::cargarManga
    ) {
        ControlesBiblioteca(
            estado = estado,
            onToggleFavorito = viewModel::toggleFavorito,
            onActualizarCapitulo = viewModel::actualizarCapitulo,
            onToggleCompletado = viewModel::toggleCompletado
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControlesBiblioteca(
    estado: MangaDetailUiState,
    onToggleFavorito: () -> Unit,
    onActualizarCapitulo: (Int) -> Unit,
    onToggleCompletado: () -> Unit
) {
    val manga = estado.manga ?: return
    val habilitado = !estado.guardando
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = onToggleFavorito,
        enabled = habilitado
    ) {
        Icon(if (estado.esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(if (estado.esFavorito) "Quitar de favoritos" else "Añadir a favoritos")
    }
    estado.errorAccion?.let { Text(it, color = MaterialTheme.colorScheme.error) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tu progreso de lectura", style = MaterialTheme.typography.titleLarge)
            val total = manga.totalCapitulos?.takeIf { it > 0 }
            if (total == null) {
                Text("No se conoce el total de capítulos de esta obra.")
                return@Column
            }
            val actual = (estado.progreso?.capituloActual ?: 0).coerceIn(0, total)
            val completado = actual == total
            var slider by remember(manga.id, actual, total) { mutableFloatStateOf(actual.toFloat()) }
            Text("Capítulo ${slider.roundToInt()} de $total")
            LinearProgressIndicator(
                progress = { actual.toFloat() / total },
                modifier = Modifier.fillMaxWidth()
            )
            estado.progreso?.let {
                val locale = ConfigurationCompat
                    .getLocales(LocalConfiguration.current)[0]
                    ?: Locale.ROOT

                val fecha = remember(locale) {
                    SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
                }

                Text(
                    text = "Última lectura: ${fecha.format(Date(it.fechaUltimaLectura))}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Slider(
                value = slider,
                onValueChange = { slider = it },
                onValueChangeFinished = { onActualizarCapitulo(slider.roundToInt()) },
                valueRange = 0f..total.toFloat(),
                enabled = habilitado
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onActualizarCapitulo(actual - 1) },
                    enabled = habilitado && actual > 0) { Text("-1") }
                Button(onClick = { onActualizarCapitulo(actual + 1) },
                    enabled = habilitado && actual < total) { Text("+1") }
                FilterChip(
                    selected = completado,
                    onClick = onToggleCompletado,
                    enabled = habilitado,
                    label = { Text(if (completado) "Reabrir lectura" else "Marcar completado") }
                )
            }
        }
    }
}
