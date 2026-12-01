package edu.ucam.mangateka.ui.favoritos

import edu.ucam.mangateka.data.local.entity.FavoritoEntity

data class FavoritosUiState(
    val listaFavoritos: List<FavoritoEntity> = emptyList(),
    val cargando: Boolean = false,
    val busqueda: String = "",
    val error: String? = null
)
