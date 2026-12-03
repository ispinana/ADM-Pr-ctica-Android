package edu.ucam.mangateka

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import edu.ucam.mangateka.ui.catalog.CatalogoContenido
import edu.ucam.mangateka.viewmodel.CatalogoViewModel

@Composable
fun HomeScreen(
    abrirManga: (String) -> Unit = {},
    viewModel: CatalogoViewModel = hiltViewModel(),
    contenidoPerfil: (@Composable () -> Unit)? = null
) {
    var seccion by rememberSaveable { mutableStateOf("Inicio") }
    val estado by viewModel.estado.collectAsState()
    val secciones = listOf("Inicio", "Explorar", "Favoritos") +
        if (contenidoPerfil != null) listOf("Perfil") else emptyList()

    Scaffold(
        bottomBar = {
            NavigationBar {
                secciones.forEach { item ->
                    NavigationBarItem(
                        selected = seccion == item,
                        onClick = { seccion = item },
                        icon = {
                            Text(
                                when (item) {
                                    "Inicio" -> "⌂"
                                    "Explorar" -> "⌕"
                                    "Favoritos" -> "♡"
                                    else -> "●"
                                }
                            )
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (seccion) {
            "Perfil" -> Box(modifier) { contenidoPerfil?.invoke() }
            "Favoritos" -> Box(modifier, contentAlignment = Alignment.Center) {
                Text("Favoritos no está disponible en esta versión.")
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
