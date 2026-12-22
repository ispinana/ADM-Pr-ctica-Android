package edu.ucam.mangateka.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucam.mangateka.data.repository.CatalogoRepository
import edu.ucam.mangateka.data.repository.FavoritosRepository
import edu.ucam.mangateka.data.repository.HistorialRepository
import edu.ucam.mangateka.navigation.Routes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MangaDetailViewModel @Inject constructor(
    private val catalogoRepository: CatalogoRepository,
    private val favoritosRepository: FavoritosRepository,
    private val historialRepository: HistorialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val mangaId = savedStateHandle.get<String>(Routes.MANGA_ID).orEmpty()
    private val _estado = MutableStateFlow(MangaDetailUiState())
    val estado = _estado.asStateFlow()
    private var carga: Job? = null

    init { cargarManga() }

    fun cargarManga() {
        if (_estado.value.guardando) return
        carga?.cancel()
        _estado.value = MangaDetailUiState()
        carga = viewModelScope.launch {
            try {
                val manga = if (mangaId.isBlank()) null else catalogoRepository.obtenerManga(mangaId)
                if (manga == null) {
                    _estado.value = MangaDetailUiState(cargando = false, error = "No se encontró la obra")
                    return@launch
                }
                // Un único colector combina los dos flujos locales para la misma obra.
                combine(
                    favoritosRepository.esFavorito(mangaId),
                    historialRepository.obtenerProgresoManga(mangaId)
                ) { favorito, progreso -> favorito to progreso }
                    .collect { (favorito, progreso) ->
                        _estado.update {
                            it.copy(manga = manga, esFavorito = favorito, progreso = progreso,
                                cargando = false, error = null)
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _estado.value = MangaDetailUiState(cargando = false, error = "No se pudo cargar la obra")
            }
        }
    }

    fun toggleFavorito() {
        val manga = _estado.value.manga ?: return
        guardar {
            favoritosRepository.toggleFavorito(
                mangaId = manga.id,
                titulo = manga.titulo,
                genero = manga.generos.joinToString(" / "),
                rating = manga.rating ?: -1.0
            )
        }
    }

    fun actualizarCapitulo(capitulo: Int) {
        val manga = _estado.value.manga ?: return
        val total = manga.totalCapitulos?.takeIf { it > 0 } ?: return
        guardar {
            historialRepository.guardarOActualizarLectura(
                mangaId = manga.id,
                titulo = manga.titulo,
                capituloActual = capitulo,
                totalCapitulos = total
            )
        }
    }

    fun toggleCompletado() {
        val actual = _estado.value
        val manga = actual.manga ?: return
        val total = manga.totalCapitulos?.takeIf { it > 0 } ?: return
        // Completar equivale a leer todos los capítulos; reabrir, a dejar uno pendiente.
        val nuevo = if ((actual.progreso?.capituloActual ?: 0) >= total) total - 1 else total
        actualizarCapitulo(nuevo)
    }

    private fun guardar(accion: suspend () -> Unit) {
        val actual = _estado.value
        if (actual.cargando || actual.guardando || actual.error != null) return
        _estado.update { it.copy(guardando = true, errorAccion = null) }
        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _estado.update { it.copy(errorAccion = "No se pudo guardar el cambio. Inténtalo de nuevo.") }
            } finally {
                _estado.update { it.copy(guardando = false) }
            }
        }
    }
}
