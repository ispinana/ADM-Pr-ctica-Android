package edu.ucam.mangateka.data.local.dao

import androidx.room.*
import edu.ucam.mangateka.data.local.entity.FavoritoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritosDao {

    @Query("SELECT * FROM favoritos WHERE userId = :userId ORDER BY fechaAgregado DESC")
    fun getFavoritosForUser(userId: String): Flow<List<FavoritoEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE userId = :userId AND mangaId = :mangaId)")
    fun esFavorito(userId: String, mangaId: String): Flow<Boolean>

    @Query("SELECT * FROM favoritos WHERE userId = :userId AND mangaId = :mangaId LIMIT 1")
    suspend fun getFavoritoDirecto(userId: String, mangaId: String): FavoritoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorito(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE userId = :userId AND mangaId = :mangaId")
    suspend fun deleteFavorito(userId: String, mangaId: String)
}
