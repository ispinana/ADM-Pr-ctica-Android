package edu.ucam.mangateka

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onMangaClick: (String) -> Unit = {},
    contenidoPerfil: (@Composable () -> Unit)? = null,
    contenidoFavoritos: (@Composable () -> Unit)? = null,
    contenidoHistorial: (@Composable () -> Unit)? = null
) {
    var busqueda by remember { mutableStateOf("") }
    var seccion by remember { mutableStateOf("Home") }
    var subTabBiblioteca by remember { mutableIntStateOf(0) } // 0: Favoritos/Guardados, 1: Historial/Lecturas

    val mangas = listOf(
        "One Piece",
        "Naruto",
        "Attack on Titan",
        "Death Note",
        "Dragon Ball"
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val secciones = listOf(
                    Triple("Home", Icons.Default.Home, "Home"),
                    Triple("Buscar", Icons.Default.Search, "Buscar"),
                    Triple("Biblioteca", Icons.Default.Book, "Biblioteca")
                ) + if (contenidoPerfil != null) {
                    listOf(Triple("Perfil", Icons.Default.Person, "Perfil"))
                } else emptyList()

                secciones.forEach { (nombre, icono, desc) ->
                    NavigationBarItem(
                        selected = seccion == nombre,
                        onClick = { seccion = nombre },
                        icon = { Icon(icono, contentDescription = desc) },
                        label = { Text(nombre) }
                    )
                }
            }
        }
    ) { padding ->

        when (seccion) {
            "Perfil" -> {
                if (contenidoPerfil != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        contenidoPerfil()
                    }
                }
            }

            "Biblioteca" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    SecondaryTabRow(selectedTabIndex = subTabBiblioteca) {
                        Tab(
                            selected = subTabBiblioteca == 0,
                            onClick = { subTabBiblioteca = 0 },
                            text = { Text("Favoritos (Guardados)", fontWeight = FontWeight.SemiBold) }
                        )
                        Tab(
                            selected = subTabBiblioteca == 1,
                            onClick = { subTabBiblioteca = 1 },
                            text = { Text("Historial (Lecturas)", fontWeight = FontWeight.SemiBold) }
                        )
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (subTabBiblioteca == 0 && contenidoFavoritos != null) {
                            contenidoFavoritos()
                        } else if (subTabBiblioteca == 1 && contenidoHistorial != null) {
                            contenidoHistorial()
                        }
                    }
                }
            }

            "Buscar" -> {
                // Placeholder para la sección de búsqueda y categorías (Ágata)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Buscar en el Catálogo",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        label = { Text("Filtros por categoría / género") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Text(
                        text = "Explora el catálogo completo de Mangateka por categorías y géneros.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                // Home -> Recomendaciones
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Mangateka",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Text(
                            text = "Descubre tu próximo manga favorito",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = busqueda,
                            onValueChange = { busqueda = it },
                            label = { Text("Buscar mangas") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "¡Bienvenido a Mangateka!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Recomendaciones y novedades destacadas para ti.",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Recomendaciones populares",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(
                        mangas.filter {
                            it.contains(busqueda, ignoreCase = true)
                        }
                    ) { manga ->
                        val mangaId = manga.lowercase().replace(" ", "-")

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMangaClick(mangaId) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = manga,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Toca para ver detalle y guardar u organizar lectura",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
