package edu.ucam.mangateka.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucam.mangateka.data.repository.HistorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorialViewModel @Inject constructor(
    private val historialRepository: HistorialRepository
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    private val _filtroSoloCompletados = MutableStateFlow(false)

    val estado: StateFlow<HistorialUiState> = combine(
        historialRepository.obtenerHistorial(),
        _busqueda,
        _filtroSoloCompletados
    ) { lista, busqueda, soloCompletados ->
        val filtrados = lista.filter { item ->
            val coincideBusqueda = busqueda.isBlank() || item.titulo.contains(busqueda, ignoreCase = true)
            val coincideFiltro = !soloCompletados || item.completado
            coincideBusqueda && coincideFiltro
        }
        HistorialUiState(
            listaHistorial = filtrados,
            busqueda = busqueda,
            filtroSoloCompletados = soloCompletados,
            cargando = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistorialUiState(cargando = true)
    )

    fun onBusquedaChanged(query: String) {
        _busqueda.value = query
    }

    fun toggleFiltroCompletados() {
        _filtroSoloCompletados.value = !_filtroSoloCompletados.value
    }

    fun incrementarCapitulo(mangaId: String, capituloActual: Int, totalCapitulos: Int, titulo: String, imagenUrl: String) {
        viewModelScope.launch {
            val nuevoCapitulo = (capituloActual + 1).coerceAtMost(totalCapitulos)
            historialRepository.guardarOActualizarLectura(
                mangaId = mangaId,
                titulo = titulo,
                imagenUrl = imagenUrl,
                capituloActual = nuevoCapitulo,
                totalCapitulos = totalCapitulos
            )
        }
    }

    fun decrementarCapitulo(mangaId: String, capituloActual: Int, totalCapitulos: Int, titulo: String, imagenUrl: String) {
        viewModelScope.launch {
            val nuevoCapitulo = (capituloActual - 1).coerceAtLeast(0)
            historialRepository.guardarOActualizarLectura(
                mangaId = mangaId,
                titulo = titulo,
                imagenUrl = imagenUrl,
                capituloActual = nuevoCapitulo,
                totalCapitulos = totalCapitulos
            )
        }
    }

    fun toggleCompletado(mangaId: String, estadoActual: Boolean) {
        viewModelScope.launch {
            historialRepository.cambiarEstadoCompletado(mangaId, !estadoActual)
        }
    }

    fun eliminarHistorial(mangaId: String) {
        viewModelScope.launch {
            historialRepository.eliminarHistorial(mangaId)
        }
    }
}
