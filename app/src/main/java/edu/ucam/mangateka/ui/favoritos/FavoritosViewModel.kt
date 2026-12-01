package edu.ucam.mangateka.ui.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucam.mangateka.data.repository.FavoritosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritosViewModel @Inject constructor(
    private val favoritosRepository: FavoritosRepository
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    private val _cargando = MutableStateFlow(false)

    val estado: StateFlow<FavoritosUiState> = combine(
        favoritosRepository.obtenerFavoritos(),
        _busqueda,
        _cargando
    ) { lista, busqueda, cargando ->
        val filtrados = if (busqueda.isBlank()) {
            lista
        } else {
            lista.filter { it.titulo.contains(busqueda, ignoreCase = true) }
        }
        FavoritosUiState(
            listaFavoritos = filtrados,
            busqueda = busqueda,
            cargando = cargando
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FavoritosUiState(cargando = true)
    )

    fun onBusquedaChanged(nuevaBusqueda: String) {
        _busqueda.value = nuevaBusqueda
    }

    fun eliminarFavorito(mangaId: String) {
        viewModelScope.launch {
            favoritosRepository.eliminarFavorito(mangaId)
        }
    }
}
