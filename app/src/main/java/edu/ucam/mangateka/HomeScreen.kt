package edu.ucam.mangateka

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import edu.ucam.mangateka.ui.catalog.CatalogoContenido
import edu.ucam.mangateka.viewmodel.CatalogoViewModel

@Composable
fun HomeScreen(
    abrirManga: (String) -> Unit = {},
    viewModel: CatalogoViewModel = hiltViewModel(),
    contenidoPerfil: (@Composable () -> Unit)? = null,
    contenidoFavoritos: (@Composable () -> Unit)? = null,
    contenidoHistorial: (@Composable () -> Unit)? = null
) {
    var seccion by rememberSaveable { mutableStateOf("Inicio") }
    var subTabBiblioteca by rememberSaveable { mutableStateOf(0) }
    val estado by viewModel.estado.collectAsState()
    val colores = MaterialTheme.colorScheme
    val secciones = listOf(
        "Inicio" to R.drawable.ic_manga_libro,
        "Explorar" to R.drawable.ic_manga_buscar,
        "Biblioteca" to R.drawable.ic_manga_corazon
    ) + if (contenidoPerfil != null) {
        listOf("Perfil" to R.drawable.ic_manga_perfil)
    } else {
        emptyList()
    }

    Scaffold(
        containerColor = colores.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = colores.onSurface.copy(alpha = 0.72f))
                NavigationBar(containerColor = colores.surface, tonalElevation = 0.dp) {
                    secciones.forEach { (nombre, icono) ->
                        NavigationBarItem(
                            selected = seccion == nombre,
                            onClick = { seccion = nombre },
                            icon = { Icon(painterResource(icono), contentDescription = null) },
                            label = { Text(nombre) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = colores.primaryContainer,
                                selectedIconColor = colores.onPrimaryContainer,
                                selectedTextColor = colores.primary,
                                unselectedIconColor = colores.onSurfaceVariant,
                                unselectedTextColor = colores.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (seccion) {
            "Perfil" -> Box(modifier) { contenidoPerfil?.invoke() }
            "Biblioteca" -> Column(modifier) {
                SecondaryTabRow(selectedTabIndex = subTabBiblioteca) {
                    Tab(
                        selected = subTabBiblioteca == 0,
                        onClick = { subTabBiblioteca = 0 },
                        text = { Text("Favoritos") }
                    )
                    Tab(
                        selected = subTabBiblioteca == 1,
                        onClick = { subTabBiblioteca = 1 },
                        text = { Text("Historial") }
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (subTabBiblioteca == 0) {
                        contenidoFavoritos?.invoke()
                    } else {
                        contenidoHistorial?.invoke()
                    }
                }
            }
            else -> CatalogoContenido(
                estado = estado,
                explorar = seccion == "Explorar",
                onBusqueda = viewModel::cambiarBusqueda,
                onGenero = viewModel::seleccionarGenero,
                onReintentar = viewModel::cargarCatalogo,
                onAbrirManga = abrirManga,
                modifier = modifier
            )
        }
    }
}
