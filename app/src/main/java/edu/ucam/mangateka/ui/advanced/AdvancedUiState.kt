package edu.ucam.mangateka.ui.advanced

data class AdvancedUiState(
    val cargando: Boolean = true,
    val totalMangas: Int = 0,
    val capitulosLeidos: Int = 0,
    val mangasCompletados: Int = 0,
    val progresoReciente: List<ReadingProgress> = emptyList(),
    val sensorLuzDisponible: Boolean = false,
    val iluminacionLux: Float? = null,
    val acelerometroDisponible: Boolean = false,
    val aceleracion: Float? = null
)

data class ReadingProgress(
    val titulo: String,
    val porcentaje: Float
)
