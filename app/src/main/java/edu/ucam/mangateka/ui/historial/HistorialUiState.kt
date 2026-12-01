package edu.ucam.mangateka.ui.historial

import edu.ucam.mangateka.data.local.entity.HistorialEntity

data class HistorialUiState(
    val listaHistorial: List<HistorialEntity> = emptyList(),
    val cargando: Boolean = false,
    val filtroSoloCompletados: Boolean = false,
    val busqueda: String = "",
    val error: String? = null
)
