package edu.ucam.mangateka.data.repository

import edu.ucam.mangateka.data.local.dao.FavoritosDao
import edu.ucam.mangateka.data.local.entity.FavoritoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritosRepository @Inject constructor(
    private val favoritosDao: FavoritosDao,
    private val authRepository: AuthRepository
) {
    fun obtenerFavoritos(): Flow<List<FavoritoEntity>> {
        val uid = authRepository.uidActual ?: return flowOf(emptyList())
        return favoritosDao.getFavoritosForUser(uid)
    }

    fun esFavorito(mangaId: String): Flow<Boolean> {
        val uid = authRepository.uidActual ?: return flowOf(false)
        return favoritosDao.esFavorito(uid, mangaId)
    }

    suspend fun toggleFavorito(
        mangaId: String,
        titulo: String,
        imagenUrl: String = "",
        genero: String = "Shonen",
        rating: Double = 4.5
    ) {
        val uid = authRepository.uidActual ?: return
        val favoritoExistente = favoritosDao.getFavoritoDirecto(uid, mangaId)
        if (favoritoExistente != null) {
            favoritosDao.deleteFavorito(uid, mangaId)
        } else {
            favoritosDao.insertFavorito(
                FavoritoEntity(
                    userId = uid,
                    mangaId = mangaId,
                    titulo = titulo,
                    imagenUrl = imagenUrl,
                    genero = genero,
                    rating = rating
                )
            )
        }
    }

    suspend fun eliminarFavorito(mangaId: String) {
        val uid = authRepository.uidActual ?: return
        favoritosDao.deleteFavorito(uid, mangaId)
    }
}
