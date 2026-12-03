package edu.ucam.mangateka.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucam.mangateka.data.model.MangaCatalogo
import edu.ucam.mangateka.data.repository.CatalogoRepository
import java.text.Normalizer
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogoUiState(
    val mangas: List<MangaCatalogo> = emptyList(),
    val resultados: List<MangaCatalogo> = emptyList(),
    val generos: List<String> = emptyList(),
    val busqueda: String = "",
    val generoSeleccionado: String? = null,
    val cargando: Boolean = true,
    val error: Boolean = false
)

@HiltViewModel
class CatalogoViewModel @Inject constructor(
    private val repositorio: CatalogoRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val catalogo = MutableStateFlow(CatalogoUiState())
    private val busqueda = savedStateHandle.getStateFlow("busqueda", "")
    private val genero = savedStateHandle.getStateFlow<String?>("genero", null)
    private var carga: Job? = null

    val estado = combine(catalogo, busqueda, genero) { datos, texto, categoria ->
        val consulta = normalizar(texto.trim())
        val generos = datos.mangas.flatMap { it.generos }
            .distinctBy(::normalizar)
            .sortedBy(::normalizar)

        datos.copy(
            busqueda = texto,
            generoSeleccionado = generos.firstOrNull { normalizar(it) == categoria },
            generos = generos,
            resultados = datos.mangas.filter { manga ->
                val coincideGenero = categoria == null ||
                    manga.generos.any { normalizar(it) == categoria }
                val coincideTexto = normalizar(manga.titulo).contains(consulta) ||
                    normalizar(manga.autor).contains(consulta)
                coincideGenero && coincideTexto
            }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CatalogoUiState())

    init {
        cargarCatalogo()
    }

    fun cambiarBusqueda(texto: String) {
        savedStateHandle["busqueda"] = texto
    }

    fun seleccionarGenero(nombre: String?) {
        savedStateHandle["genero"] = nombre?.let(::normalizar)
    }

    fun cargarCatalogo() {
        if (carga?.isActive == true) return
        carga = viewModelScope.launch {
            catalogo.value = CatalogoUiState()
            try {
                val mangas = repositorio.obtenerCatalogo()
                val seleccionado = genero.value
                if (seleccionado != null &&
                    mangas.none { manga -> manga.generos.any { normalizar(it) == seleccionado } }
                ) {
                    seleccionarGenero(null)
                }
                catalogo.value = CatalogoUiState(mangas = mangas, cargando = false)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                catalogo.value = CatalogoUiState(cargando = false, error = true)
            }
        }
    }

    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(MARCAS_DIACRITICAS, "")

    private companion object {
        val MARCAS_DIACRITICAS = Regex("\\p{M}+")
    }
}
