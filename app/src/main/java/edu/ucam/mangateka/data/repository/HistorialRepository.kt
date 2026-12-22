package edu.ucam.mangateka.data.repository

import edu.ucam.mangateka.data.local.dao.HistorialDao
import edu.ucam.mangateka.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistorialRepository @Inject constructor(
    private val historialDao: HistorialDao,
    private val authRepository: AuthRepository
) {
    fun obtenerHistorial(): Flow<List<HistorialEntity>> {
        val uid = authRepository.uidActual ?: return flowOf(emptyList())
        return historialDao.getHistorialForUser(uid)
    }

    fun obtenerProgresoManga(mangaId: String): Flow<HistorialEntity?> {
        val uid = authRepository.uidActual ?: return flowOf(null)
        return historialDao.getProgresoManga(uid, mangaId)
    }

    suspend fun guardarOActualizarLectura(
        mangaId: String,
        titulo: String,
        imagenUrl: String = "",
        capituloActual: Int,
        totalCapitulos: Int
    ) {
        val uid = authRepository.uidActual ?: return
        require(totalCapitulos > 0) { "El total de capítulos debe ser positivo" }
        val capituloValidado = capituloActual.coerceIn(0, totalCapitulos)
        val completado = capituloValidado == totalCapitulos
        val registro = HistorialEntity(
            userId = uid,
            mangaId = mangaId,
            titulo = titulo,
            imagenUrl = imagenUrl,
            capituloActual = capituloValidado,
            totalCapitulos = totalCapitulos,
            fechaUltimaLectura = System.currentTimeMillis(),
            completado = completado
        )
        historialDao.insertOrUpdateHistorial(registro)
    }

    suspend fun actualizarCapitulo(mangaId: String, capitulo: Int) {
        val uid = authRepository.uidActual ?: return
        historialDao.updateCapitulo(uid, mangaId, capitulo)
    }

    suspend fun cambiarEstadoCompletado(mangaId: String, nuevoEstado: Boolean) {
        val uid = authRepository.uidActual ?: return
        historialDao.updateCompletado(uid, mangaId, nuevoEstado)
    }

    suspend fun eliminarHistorial(mangaId: String) {
        val uid = authRepository.uidActual ?: return
        historialDao.deleteHistorial(uid, mangaId)
    }
}
