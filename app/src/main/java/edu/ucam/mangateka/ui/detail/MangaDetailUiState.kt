package edu.ucam.mangateka.ui.detail

import edu.ucam.mangateka.data.local.entity.HistorialEntity
import edu.ucam.mangateka.data.model.MangaCatalogo

data class MangaDetailUiState(
    val manga: MangaCatalogo? = null,
    val esFavorito: Boolean = false,
    val progreso: HistorialEntity? = null,
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null,
    val errorAccion: String? = null
)
