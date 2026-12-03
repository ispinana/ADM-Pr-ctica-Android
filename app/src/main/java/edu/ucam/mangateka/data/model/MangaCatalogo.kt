package edu.ucam.mangateka.data.model

data class MangaCatalogo(
    val id: String,
    val titulo: String,
    val autor: String,
    val generos: List<String>,
    val sinopsis: String,
    val rating: Double?,
    val totalCapitulos: Int?
)
