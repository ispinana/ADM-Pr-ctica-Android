package edu.ucam.mangateka.ui.detail

import edu.ucam.mangateka.data.local.entity.HistorialEntity

data class MangaDetailUiState(
    val mangaId: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val genero: String = "",
    val autor: String = "",
    val rating: Double = 0.0,
    val totalCapitulos: Int = 100,
    val imagenUrl: String = "",
    val esFavorito: Boolean = false,
    val progreso: HistorialEntity? = null,
    val cargando: Boolean = false
)
