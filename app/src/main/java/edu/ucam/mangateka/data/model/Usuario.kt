package edu.ucam.mangateka.data.model

data class Usuario(val id: String = "", val email: String = "", val nombre: String = "",
                   val rol: String = "lector", val fotoUrl: String = "")