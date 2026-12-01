package edu.ucam.mangateka.navigation

object Routes {

    // Autenticación
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Zona privada
    const val HOME = "home"
    const val FAVORITOS = "favoritos"
    const val HISTORIAL = "historial"
    const val MANGA_DETAIL = "manga_detail/{mangaId}"

    fun mangaDetail(mangaId: String): String = "manga_detail/$mangaId"
}
