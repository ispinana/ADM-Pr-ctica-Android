package edu.ucam.mangateka.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.data.model.MangaCatalogo
import edu.ucam.mangateka.viewmodel.CatalogoUiState

@Composable
internal fun CatalogoContenido(
    estado: CatalogoUiState,
    explorar: Boolean,
    onBusqueda: (String) -> Unit,
    onGenero: (String?) -> Unit,
    onReintentar: () -> Unit,
    onAbrirManga: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (explorar) "Explorar" else "Mangateka",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 16.dp)
        )
        OutlinedTextField(
            value = estado.busqueda,
            onValueChange = onBusqueda,
            label = { Text("Buscar por título o autor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            trailingIcon = if (estado.busqueda.isNotEmpty()) {
                { TextButton(onClick = { onBusqueda("") }) { Text("Borrar") } }
            } else null
        )

        if (estado.generos.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = estado.generoSeleccionado == null,
                        onClick = { onGenero(null) },
                        label = { Text("Todos") }
                    )
                }
                items(estado.generos, key = { it }) { genero ->
                    val seleccionado = estado.generoSeleccionado == genero
                    FilterChip(
                        selected = seleccionado,
                        onClick = { onGenero(if (seleccionado) null else genero) },
                        label = { Text(genero) }
                    )
                }
            }
        }

        when {
            estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            estado.error -> MensajeCatalogo("No se pudo cargar el catálogo.", onReintentar)
            estado.mangas.isEmpty() -> MensajeCatalogo("Todavía no hay mangas en el catálogo.", onReintentar)
            estado.resultados.isEmpty() -> MensajeCatalogo("No hay mangas que coincidan con los filtros.")
            explorar -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.resultados, key = { it.id }) { manga ->
                    TarjetaManga(manga) { onAbrirManga(manga.id) }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.resultados, key = { it.id }) { manga ->
                    TarjetaManga(manga) { onAbrirManga(manga.id) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaManga(manga: MangaCatalogo, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                manga.titulo,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (manga.autor.isNotEmpty()) {
                Text(manga.autor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (manga.generos.isNotEmpty()) {
                Text(
                    manga.generos.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun MensajeCatalogo(mensaje: String, onReintentar: (() -> Unit)? = null) {
    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(mensaje)
            if (onReintentar != null) {
                Button(onClick = onReintentar) { Text("Volver a cargar") }
            }
        }
    }
}
