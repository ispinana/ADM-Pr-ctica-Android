package edu.ucam.mangateka.data.local.dao

import androidx.room.*
import edu.ucam.mangateka.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialDao {

    @Query("SELECT * FROM historial WHERE userId = :userId ORDER BY fechaUltimaLectura DESC")
    fun getHistorialForUser(userId: String): Flow<List<HistorialEntity>>

    @Query("SELECT * FROM historial WHERE userId = :userId AND mangaId = :mangaId")
    fun getProgresoManga(userId: String, mangaId: String): Flow<HistorialEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateHistorial(historial: HistorialEntity)

    @Query("UPDATE historial SET capituloActual = MIN(MAX(:capitulo, 0), totalCapitulos), completado = (MIN(MAX(:capitulo, 0), totalCapitulos) = totalCapitulos), fechaUltimaLectura = :fecha WHERE userId = :userId AND mangaId = :mangaId")
    suspend fun updateCapitulo(userId: String, mangaId: String, capitulo: Int, fecha: Long = System.currentTimeMillis())

    @Query("UPDATE historial SET completado = :completado, capituloActual = CASE WHEN :completado THEN totalCapitulos ELSE MIN(capituloActual, MAX(totalCapitulos - 1, 0)) END, fechaUltimaLectura = :fecha WHERE userId = :userId AND mangaId = :mangaId")
    suspend fun updateCompletado(userId: String, mangaId: String, completado: Boolean, fecha: Long = System.currentTimeMillis())

    @Query("DELETE FROM historial WHERE userId = :userId AND mangaId = :mangaId")
    suspend fun deleteHistorial(userId: String, mangaId: String)
}
