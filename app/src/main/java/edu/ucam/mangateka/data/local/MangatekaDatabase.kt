package edu.ucam.mangateka.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import edu.ucam.mangateka.data.local.dao.FavoritosDao
import edu.ucam.mangateka.data.local.dao.HistorialDao
import edu.ucam.mangateka.data.local.entity.FavoritoEntity
import edu.ucam.mangateka.data.local.entity.HistorialEntity

@Database(
    entities = [FavoritoEntity::class, HistorialEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MangatekaDatabase : RoomDatabase() {
    abstract fun favoritosDao(): FavoritosDao
    abstract fun historialDao(): HistorialDao
}
