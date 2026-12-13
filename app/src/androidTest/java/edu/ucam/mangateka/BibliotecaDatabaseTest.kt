package edu.ucam.mangateka

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import edu.ucam.mangateka.data.local.MangatekaDatabase
import edu.ucam.mangateka.data.local.entity.FavoritoEntity
import edu.ucam.mangateka.data.local.entity.HistorialEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BibliotecaDatabaseTest {
    private lateinit var db: MangatekaDatabase

    @Before
    fun preparar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, MangatekaDatabase::class.java).build()
    }

    @After
    fun cerrar() { db.close() }

    @Test
    fun favoritosSeparadosPorUsuario() = runBlocking {
        val dao = db.favoritosDao()
        dao.insertFavorito(FavoritoEntity("usuarioA", "obra1", "Obra"))
        dao.insertFavorito(FavoritoEntity("usuarioB", "obra1", "Obra"))
        dao.deleteFavorito("usuarioA", "obra1")
        assertFalse(dao.esFavorito("usuarioA", "obra1").first())
        assertTrue(dao.esFavorito("usuarioB", "obra1").first())
    }

    @Test
    fun progresoYCompletadoCoherentes() = runBlocking {
        val dao = db.historialDao()
        dao.insertOrUpdateHistorial(HistorialEntity("usuarioA", "obra1", "Obra",
            capituloActual = 0, totalCapitulos = 1))
        dao.insertOrUpdateHistorial(HistorialEntity("usuarioB", "obra1", "Obra",
            capituloActual = 0, totalCapitulos = 1))
        dao.updateCompletado("usuarioA", "obra1", true)
        val completada = requireNotNull(dao.getProgresoManga("usuarioA", "obra1").first())
        assertEquals(1, completada.capituloActual)
        assertTrue(completada.completado)
        dao.updateCompletado("usuarioA", "obra1", false)
        val reabierta = requireNotNull(dao.getProgresoManga("usuarioA", "obra1").first())
        assertEquals(0, reabierta.capituloActual)
        assertFalse(reabierta.completado)
        dao.updateCapitulo("usuarioA", "obra1", 99)
        val limite = requireNotNull(dao.getProgresoManga("usuarioA", "obra1").first())
        assertEquals(1, limite.capituloActual)
        assertTrue(limite.completado)
        dao.updateCapitulo("usuarioA", "obra1", -5)
        val inicio = requireNotNull(dao.getProgresoManga("usuarioA", "obra1").first())
        assertEquals(0, inicio.capituloActual)
        assertFalse(inicio.completado)
        assertEquals(0, requireNotNull(dao.getProgresoManga("usuarioB", "obra1").first()).capituloActual)
    }
}
