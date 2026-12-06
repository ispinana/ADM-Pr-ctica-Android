package edu.ucam.mangateka.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import edu.ucam.mangateka.data.local.MangatekaDatabase
import edu.ucam.mangateka.data.local.dao.FavoritosDao
import edu.ucam.mangateka.data.local.dao.HistorialDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMangatekaDatabase(
        @ApplicationContext context: Context
    ): MangatekaDatabase {
        return Room.databaseBuilder(
            context,
            MangatekaDatabase::class.java,
            "mangateka_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideFavoritosDao(db: MangatekaDatabase): FavoritosDao {
        return db.favoritosDao()
    }

    @Provides
    fun provideHistorialDao(db: MangatekaDatabase): HistorialDao {
        return db.historialDao()
    }
}
