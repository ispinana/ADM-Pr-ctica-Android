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
    private const val CATALOG_MANGA_DETAIL = "manga_detail"
    const val MANGA_DETAIL_ROUTE = "$CATALOG_MANGA_DETAIL/{$MANGA_ID}"
    private const val LIBRARY_MANGA_DETAIL = "library_manga_detail"
    const val LIBRARY_DETAIL_ROUTE = "$LIBRARY_MANGA_DETAIL/{$MANGA_ID}"

    fun catalogoDetail(mangaId: String): String = "$CATALOG_MANGA_DETAIL/${Uri.encode(mangaId)}"
    fun mangaDetail(mangaId: String): String = "$LIBRARY_MANGA_DETAIL/${Uri.encode(mangaId)}"
}
