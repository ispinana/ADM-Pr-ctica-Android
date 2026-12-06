package edu.ucam.mangateka.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "favoritos",
    primaryKeys = ["userId", "mangaId"]
)
data class FavoritoEntity(
    val userId: String,
    val mangaId: String,
    val titulo: String,
    val imagenUrl: String = "",
    val genero: String = "Manga",
    val rating: Double = 4.5,
    val fechaAgregado: Long = System.currentTimeMillis()
)
