package edu.ucam.mangateka.ui.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.R
import edu.ucam.mangateka.data.model.MangaCatalogo
import edu.ucam.mangateka.ui.theme.RojoEditorial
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
    val margenes = PaddingValues(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 20.dp)
    val lista = Modifier.widthIn(max = 920.dp).fillMaxSize()
    val mangas = if (explorar) estado.resultados else estado.mangas
    val cabecera: @Composable () -> Unit = {
        CabeceraCatalogo(estado, explorar, mangas.size, onBusqueda, onGenero)
    }
    val sinResultados = estado.cargando || estado.error || mangas.isEmpty()

    Box(modifier.imePadding(), contentAlignment = Alignment.TopCenter) {
        if (explorar) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                modifier = lista,
                contentPadding = margenes,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { cabecera() }
                if (sinResultados) {
                    item(span = { GridItemSpan(maxLineSpan) }) { EstadoCatalogo(estado, onReintentar) }
                } else {
                    items(mangas, key = { it.id }) { manga ->
                        TarjetaManga(manga, enCuadricula = true) { onAbrirManga(manga.id) }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = lista,
                contentPadding = margenes,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { cabecera() }
                if (sinResultados) {
                    item { EstadoCatalogo(estado, onReintentar) }
                } else {
                    items(mangas, key = { it.id }) { manga ->
                        TarjetaManga(manga, enCuadricula = false) { onAbrirManga(manga.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CabeceraCatalogo(
    estado: CatalogoUiState,
    explorar: Boolean,
    cantidad: Int,
    onBusqueda: (String) -> Unit,
    onGenero: (String?) -> Unit
) {
    val colores = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MarcoVineta(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (explorar) "Explorar" else "Mangateka",
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.semantics { heading() }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(width = 20.dp, height = 4.dp).background(RojoEditorial))
                    Text(
                        text = if (explorar) "Catálogo por géneros" else "Catálogo de manga",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (explorar) {
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = onBusqueda,
                label = { Text("Buscar por título o autor") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_manga_buscar), null) },
                trailingIcon = if (estado.busqueda.isNotEmpty()) {
                    {
                        IconButton(onClick = { onBusqueda("") }) {
                            Icon(painterResource(R.drawable.ic_manga_cerrar), "Borrar búsqueda")
                        }
                    }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colores.surface,
                    unfocusedContainerColor = colores.surface
                )
            )

            if (estado.generos.isNotEmpty()) {
                val coloresFiltro = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colores.primaryContainer,
                    selectedLabelColor = colores.onPrimaryContainer
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = estado.generoSeleccionado == null,
                            onClick = { onGenero(null) },
                            label = { Text("Todos") },
                            shape = MaterialTheme.shapes.small,
                            colors = coloresFiltro
                        )
                    }
                    items(estado.generos, key = { it }) { genero ->
                        val seleccionado = estado.generoSeleccionado == genero
                        FilterChip(
                            selected = seleccionado,
                            onClick = { onGenero(if (seleccionado) null else genero) },
                            label = { Text(genero) },
                            shape = MaterialTheme.shapes.small,
                            colors = coloresFiltro
                        )
                    }
                }
            }
        }

        if (!estado.cargando && !estado.error && estado.mangas.isNotEmpty()) {
            Text(
                text = if (cantidad == 1) "1 obra" else "$cantidad obras",
                style = MaterialTheme.typography.labelLarge,
                color = colores.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

@Composable
private fun EstadoCatalogo(estado: CatalogoUiState, onReintentar: () -> Unit) {
    when {
        estado.cargando -> Box(
            Modifier.fillMaxWidth().heightIn(min = 168.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp))
        }
        estado.error -> MensajeCatalogo(
            titulo = "No se pudo cargar el catálogo",
            onReintentar = onReintentar
        )
        estado.mangas.isEmpty() -> MensajeCatalogo(
            titulo = "Todavía no hay mangas en el catálogo",
            onReintentar = onReintentar
        )
        else -> MensajeCatalogo(
            titulo = "Sin coincidencias",
            detalle = "Prueba con otro título, autor o género.",
            icono = R.drawable.ic_manga_buscar
        )
    }
}

@Composable
private fun TarjetaManga(manga: MangaCatalogo, enCuadricula: Boolean, onClick: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colores.surface),
        border = BorderStroke(1.dp, colores.onSurface.copy(alpha = 0.72f))
    ) {
        if (enCuadricula) {
            Column {
                IlustracionManga(manga.id, Modifier.fillMaxWidth().height(112.dp))
                HorizontalDivider(color = colores.onSurface.copy(alpha = 0.72f))
                DatosTarjeta(manga, Modifier.padding(12.dp))
            }
        } else {
            Row(
                modifier = Modifier.padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IlustracionManga(
                    manga.id,
                    Modifier.size(width = 64.dp, height = 72.dp).clip(MaterialTheme.shapes.small)
                )
                DatosTarjeta(manga, Modifier.weight(1f).padding(end = 4.dp))
            }
        }
    }
}

@Composable
private fun DatosTarjeta(manga: MangaCatalogo, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = manga.titulo,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (manga.autor.isNotEmpty()) {
            Text(
                text = manga.autor,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (manga.generos.isNotEmpty()) {
            Text(
                text = manga.generos.joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun MensajeCatalogo(
    titulo: String,
    detalle: String? = null,
    icono: Int = R.drawable.ic_manga_libro,
    onReintentar: (() -> Unit)? = null
) {
    val colores = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colores.surface,
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = colores.primaryContainer,
                contentColor = colores.onPrimaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(painterResource(icono), null, Modifier.padding(10.dp).size(24.dp))
            }
            Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (detalle != null) {
                Text(
                    detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colores.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            if (onReintentar != null) {
                Button(onClick = onReintentar) { Text("Volver a cargar") }
            }
        }
    }
}