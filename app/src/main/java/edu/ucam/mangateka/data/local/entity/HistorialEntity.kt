package edu.ucam.mangateka.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "historial",
    primaryKeys = ["userId", "mangaId"]
)
data class HistorialEntity(
    val userId: String,
    val mangaId: String,
    val titulo: String,
    val imagenUrl: String = "",
    val capituloActual: Int = 1,
    val totalCapitulos: Int = 100,
    val fechaUltimaLectura: Long = System.currentTimeMillis(),
    val completado: Boolean = false
)
