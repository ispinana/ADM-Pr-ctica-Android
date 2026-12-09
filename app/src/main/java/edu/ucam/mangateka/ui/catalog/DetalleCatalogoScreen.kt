package edu.ucam.mangateka.ui.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import edu.ucam.mangateka.R
import edu.ucam.mangateka.data.model.MangaCatalogo
import edu.ucam.mangateka.ui.theme.PapelEditorial
import edu.ucam.mangateka.ui.theme.TintaEditorial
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
    val colores = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colores.background,
        topBar = {
            TopAppBar(
                title = { Text("Ficha de manga") },
                navigationIcon = {
                    IconButton(onClick = volver) {
                        Icon(painterResource(R.drawable.ic_manga_atras), contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colores.background)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when {
                estado.cargando -> CircularProgressIndicator()
                estado.error -> Box(Modifier.padding(18.dp)) {
                    MensajeCatalogo("No se pudo cargar la obra", onReintentar = viewModel::cargarCatalogo)
                }
                manga == null -> Box(Modifier.padding(18.dp)) {
                    MensajeCatalogo("No se encontró la obra", onReintentar = viewModel::cargarCatalogo)
                }
                else -> FichaManga(manga, Modifier.align(Alignment.TopCenter))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FichaManga(manga: MangaCatalogo, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val tintas = tintasPortada(manga.id)
    Column(
        modifier = modifier.widthIn(max = 760.dp).fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = 172.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(Brush.horizontalGradient(listOf(TintaEditorial, tintas.fondo))),
            contentAlignment = Alignment.CenterStart
        ) {
            MotivoEditorial(tintas.acento, Modifier.matchParentSize(), centroHorizontal = 0.91f)
            Column(
                modifier = Modifier.padding(start = 20.dp, end = 64.dp, top = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    manga.titulo,
                    style = MaterialTheme.typography.headlineLarge,
                    color = PapelEditorial,
                    modifier = Modifier.semantics { heading() }
                )
                if (manga.autor.isNotEmpty()) {
                    Text(manga.autor, style = MaterialTheme.typography.bodyLarge, color = PapelEditorial)
                }
            }
        }

        if (manga.rating != null || manga.totalCapitulos != null) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                manga.rating?.let { DatoFicha("Valoración", it.toString()) }
                manga.totalCapitulos?.let { DatoFicha("Capítulos", it.toString()) }
            }
        }

        if (manga.generos.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                manga.generos.forEach { genero ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = colores.secondaryContainer,
                        contentColor = colores.onSecondaryContainer
                    ) {
                        Text(
                            genero,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = colores.surface,
            border = BorderStroke(1.dp, colores.outlineVariant)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sinopsis",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    manga.sinopsis.ifEmpty { "Sinopsis no disponible." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = colores.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DatoFicha(etiqueta: String, valor: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Column(
            modifier = Modifier.widthIn(min = 108.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium)
            Text(valor, style = MaterialTheme.typography.titleLarge)
        }
    }
}