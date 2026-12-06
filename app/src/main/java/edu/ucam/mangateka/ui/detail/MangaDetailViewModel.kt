package edu.ucam.mangateka.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucam.mangateka.data.repository.FavoritosRepository
import edu.ucam.mangateka.data.repository.HistorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MangaDetailViewModel @Inject constructor(
    private val favoritosRepository: FavoritosRepository,
    private val historialRepository: HistorialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _estado = MutableStateFlow(MangaDetailUiState(cargando = true))
    val estado: StateFlow<MangaDetailUiState> = _estado.asStateFlow()

    init {
        val mangaIdParam: String? = savedStateHandle.get<String>("mangaId")
        if (!mangaIdParam.isNullOrBlank()) {
            cargarManga(mangaIdParam)
        }
    }

    fun cargarManga(mangaId: String) {
        // Datos mock/catálogo mientras se integra con Firestore
        val infoManga = obtenerInfoCatalogado(mangaId)
        _estado.value = _estado.value.copy(
            mangaId = mangaId,
            titulo = infoManga.titulo,
            descripcion = infoManga.descripcion,
            genero = infoManga.genero,
            autor = infoManga.autor,
            rating = infoManga.rating,
            totalCapitulos = infoManga.totalCapitulos,
            imagenUrl = infoManga.imagenUrl,
            cargando = false
        )

        viewModelScope.launch {
            favoritosRepository.esFavorito(mangaId).collectLatest { esFav ->
                _estado.value = _estado.value.copy(esFavorito = esFav)
            }
        }

        viewModelScope.launch {
            historialRepository.obtenerProgresoManga(mangaId).collectLatest { prog ->
                _estado.value = _estado.value.copy(progreso = prog)
            }
        }
    }

    fun toggleFavorito() {
        val actual = _estado.value
        if (actual.mangaId.isBlank()) return
        viewModelScope.launch {
            favoritosRepository.toggleFavorito(
                mangaId = actual.mangaId,
                titulo = actual.titulo,
                imagenUrl = actual.imagenUrl,
                genero = actual.genero,
                rating = actual.rating
            )
        }
    }

    fun actualizarCapitulo(capitulo: Int) {
        val actual = _estado.value
        if (actual.mangaId.isBlank()) return
        viewModelScope.launch {
            historialRepository.guardarOActualizarLectura(
                mangaId = actual.mangaId,
                titulo = actual.titulo,
                imagenUrl = actual.imagenUrl,
                capituloActual = capitulo,
                totalCapitulos = actual.totalCapitulos
            )
        }
    }

    fun toggleCompletado() {
        val actual = _estado.value
        val estaCompletado = actual.progreso?.completado ?: false
        if (actual.mangaId.isBlank()) return
        viewModelScope.launch {
            if (actual.progreso == null) {
                historialRepository.guardarOActualizarLectura(
                    mangaId = actual.mangaId,
                    titulo = actual.titulo,
                    imagenUrl = actual.imagenUrl,
                    capituloActual = actual.totalCapitulos,
                    totalCapitulos = actual.totalCapitulos
                )
            } else {
                historialRepository.cambiarEstadoCompletado(actual.mangaId, estaCompletado)
            }
        }
    }

    private fun obtenerInfoCatalogado(id: String): MangaMockInfo {
        return when (id.lowercase()) {
            "one-piece", "one piece", "1" -> MangaMockInfo(
                titulo = "One Piece",
                descripcion = "Monkey D. Luffy se embarca en un viaje para convertirse en el Rey de los Piratas y encontrar el legendario tesoro One Piece.",
                genero = "Aventura / Shonen",
                autor = "Eiichiro Oda",
                rating = 4.9,
                totalCapitulos = 1110,
                imagenUrl = ""
            )
            "naruto", "2" -> MangaMockInfo(
                titulo = "Naruto",
                descripcion = "Naruto Uzumaki, un joven ninja marginado, sueña con convertirse en Hokage y ser reconocido por su aldea.",
                genero = "Acción / Ninja",
                autor = "Masashi Kishimoto",
                rating = 4.8,
                totalCapitulos = 700,
                imagenUrl = ""
            )
            "attack-on-titan", "attack on titan", "3" -> MangaMockInfo(
                titulo = "Attack on Titan",
                descripcion = "La humanidad lucha por sobrevivir tras unas gigantescas murallas que la protegen de temibles criaturas conocidas como Titanes.",
                genero = "Fantasía oscura / Acción",
                autor = "Hajime Isayama",
                rating = 4.9,
                totalCapitulos = 139,
                imagenUrl = ""
            )
            "death-note", "death note", "4" -> MangaMockInfo(
                titulo = "Death Note",
                descripcion = "Un estudiante de secundaria descubre un cuaderno sobrenatural que le concede el poder de matar a cualquiera cuyo nombre escriba en él.",
                genero = "Misterio / Thriller",
                autor = "Tsugumi Ohba",
                rating = 4.7,
                totalCapitulos = 108,
                imagenUrl = ""
            )
            "dragon-ball", "dragon ball", "5" -> MangaMockInfo(
                titulo = "Dragon Ball",
                descripcion = "Goku inicia una búsqueda legendaria de las siete Esferas del Dragón mientras entrena para enfrentarse a luchadores cada vez más poderosos.",
                genero = "Artes Marciales / Shonen",
                autor = "Akira Toriyama",
                rating = 4.8,
                totalCapitulos = 519,
                imagenUrl = ""
            )
            else -> MangaMockInfo(
                titulo = id.replace("-", " ").capitalizeWords(),
                descripcion = "Información detallada de la obra $id en el catálogo de Mangateka.",
                genero = "Manga / General",
                autor = "Mangaka",
                rating = 4.5,
                totalCapitulos = 100,
                imagenUrl = ""
            )
        }
    }
}

private data class MangaMockInfo(
    val titulo: String,
    val descripcion: String,
    val genero: String,
    val autor: String,
    val rating: Double,
    val totalCapitulos: Int,
    val imagenUrl: String
)

private fun String.capitalizeWords(): String {
    return split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
}
