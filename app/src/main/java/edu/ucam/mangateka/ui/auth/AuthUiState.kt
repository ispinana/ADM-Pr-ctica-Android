package edu.ucam.mangateka.ui.auth

import edu.ucam.mangateka.data.model.Usuario

data class AuthUiState(val cargando: Boolean = false, val sesionActiva: Boolean = false, val usuario: Usuario? = null,
                       val perfilPendiente: Boolean = false, val error: String? = null, val mensaje: String? = null,
                       val inicializando: Boolean = false)
{
    val autenticado: Boolean
        get() = sesionActiva && usuario != null
}