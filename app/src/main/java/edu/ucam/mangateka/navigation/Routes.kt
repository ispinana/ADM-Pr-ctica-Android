package edu.ucam.mangateka.navigation

import android.net.Uri

object Routes {

    // Autenticación
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Zona privada
    const val HOME = "home"
    const val FAVORITOS = "favoritos"
    const val HISTORIAL = "historial"
    const val SETTINGS = "settings"
    const val GENERAL_SETTINGS = "settings/general"
    const val ADVANCED_FEATURES = "settings/advanced"

    const val MANGA_ID = "mangaId"
    private const val MANGA_DETAIL = "manga_detail"
    const val MANGA_DETAIL_ROUTE = "$MANGA_DETAIL/{$MANGA_ID}"

    fun mangaDetail(mangaId: String): String = "$MANGA_DETAIL/${Uri.encode(mangaId)}"
}
