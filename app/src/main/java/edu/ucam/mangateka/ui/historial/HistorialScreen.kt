package edu.ucam.mangateka.ui.historial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat

@Composable
fun HistorialScreen(
    viewModel: HistorialViewModel = hiltViewModel(),
    onMangaClick: (String) -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    HistorialContent(
        estado = estado,
        onBusquedaChange = viewModel::onBusquedaChanged,
        onToggleFiltroCompletados = viewModel::toggleFiltroCompletados,
        onIncrementarCapitulo = { id, cap, total, titulo, img ->
            viewModel.incrementarCapitulo(id, cap, total, titulo, img)
        },
        onDecrementarCapitulo = { id, cap, total, titulo, img ->
            viewModel.decrementarCapitulo(id, cap, total, titulo, img)
        },
        onToggleCompletado = viewModel::toggleCompletado,
        onEliminarHistorial = viewModel::eliminarHistorial,
        onMangaClick = onMangaClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialContent(
    estado: HistorialUiState,
    onBusquedaChange: (String) -> Unit,
    onToggleFiltroCompletados: () -> Unit,
    onIncrementarCapitulo: (String, Int, Int, String, String) -> Unit,
    onDecrementarCapitulo: (String, Int, Int, String, String) -> Unit,
    onToggleCompletado: (String, Boolean) -> Unit,
    onEliminarHistorial: (String) -> Unit,
    onMangaClick: (String) -> Unit
) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0]?: Locale.ROOT
    val sdf = remember(locale) { SimpleDateFormat("dd/MM/yyyy HH:mm", locale) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Lectura", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = estado.busqueda,
                    onValueChange = onBusquedaChange,
                    label = { Text("Buscar en historial") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = estado.filtroSoloCompletados,
                    onClick = onToggleFiltroCompletados,
                    label = { Text("Completados") },
                    leadingIcon = {
                        if (estado.filtroSoloCompletados) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                )
            }

            if (estado.cargando) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (estado.listaHistorial.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Text(
                            text = if (estado.busqueda.isBlank())
                                "Aún no has registrado lecturas"
                            else
                                "No se encontraron resultados en el historial",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(estado.listaHistorial, key = { it.mangaId }) { item ->
                        val progresoRatio = if (item.totalCapitulos > 0)
                            item.capituloActual.toFloat() / item.totalCapitulos.toFloat()
                        else 0f

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMangaClick(item.mangaId) },
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.titulo,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Última lectura: ${sdf.format(Date(item.fechaUltimaLectura))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onToggleCompletado(item.mangaId, item.completado) }
                                        ) {
                                            Icon(
                                                imageVector = if (item.completado) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                                                contentDescription = "Estado completado",
                                                tint = if (item.completado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        IconButton(
                                            onClick = { onEliminarHistorial(item.mangaId) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar de historial",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Capítulo ${item.capituloActual} de ${item.totalCapitulos}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Surface(
                                        color = if (item.completado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = if (item.completado) "Completado" else "Leyendo",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (item.completado) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progresoRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp),
                                    color = if (item.completado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            onDecrementarCapitulo(
                                                item.mangaId,
                                                item.capituloActual,
                                                item.totalCapitulos,
                                                item.titulo,
                                                item.imagenUrl
                                            )
                                        },
                                        enabled = item.capituloActual > 0,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Disminuir capítulo", modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("-1")
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            onIncrementarCapitulo(
                                                item.mangaId,
                                                item.capituloActual,
                                                item.totalCapitulos,
                                                item.titulo,
                                                item.imagenUrl
                                            )
                                        },
                                        enabled = item.capituloActual < item.totalCapitulos,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Aumentar capítulo", modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("+1")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
