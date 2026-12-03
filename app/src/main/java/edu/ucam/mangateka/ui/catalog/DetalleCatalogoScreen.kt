package edu.ucam.mangateka.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.viewmodel.CatalogoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleCatalogoScreen(
    mangaId: String,
    viewModel: CatalogoViewModel,
    volver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val manga = estado.mangas.firstOrNull { it.id == mangaId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de la obra") },
                navigationIcon = { TextButton(onClick = volver) { Text("Volver") } }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                estado.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                estado.error -> MensajeCatalogo("No se pudo cargar la obra.", viewModel::cargarCatalogo)
                manga == null -> MensajeCatalogo("No se encontró la obra.", viewModel::cargarCatalogo)
                else -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(manga.titulo, style = MaterialTheme.typography.headlineMedium)
                    if (manga.autor.isNotEmpty()) Text("Autor: ${manga.autor}")
                    if (manga.generos.isNotEmpty()) Text(manga.generos.joinToString(" · "))
                    manga.rating?.let { Text("Valoración: $it") }
                    manga.totalCapitulos?.let { Text("Capítulos: $it") }
                    Text("Sinopsis", style = MaterialTheme.typography.titleLarge)
                    Text(manga.sinopsis.ifEmpty { "Sinopsis no disponible." })
                }
            }
        }
    }
}
