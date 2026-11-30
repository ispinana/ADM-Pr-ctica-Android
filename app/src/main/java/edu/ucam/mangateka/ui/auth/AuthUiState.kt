package edu.ucam.mangateka.ui.auth

data class AuthUiState (val cargando: Boolean = false, val autenticado: Boolean = false,
                        val error: String? = null)