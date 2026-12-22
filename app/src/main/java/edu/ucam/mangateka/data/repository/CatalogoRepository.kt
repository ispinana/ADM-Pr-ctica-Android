package edu.ucam.mangateka.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import edu.ucam.mangateka.data.model.MangaCatalogo
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class CatalogoRepository @Inject constructor(private val db: FirebaseFirestore) {

    suspend fun obtenerCatalogo(): List<MangaCatalogo> {
        return db.collection("mangas").get().await().documents
            .mapNotNull { convertirManga(it) }
            .sortedBy { it.titulo.lowercase() }
    }

    suspend fun obtenerManga(mangaId: String): MangaCatalogo? {
        val documento = db.collection("mangas").document(mangaId).get().await()
        return convertirManga(documento)
    }

    private fun convertirManga(documento: DocumentSnapshot): MangaCatalogo? {
        val titulo = (documento.get("titulo") as? String)?.trim().orEmpty()
        if (titulo.isEmpty()) return null

        val generos = (documento.get("generos") as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()
            .ifEmpty { (documento.get("genero") as? String)?.split(",").orEmpty() }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        return MangaCatalogo(
            id = documento.id,
            titulo = titulo,
            autor = (documento.get("autor") as? String)?.trim().orEmpty(),
            generos = generos,
            sinopsis = (documento.get("sinopsis") as? String)?.trim().orEmpty(),
            rating = (documento.get("rating") as? Number)?.toDouble(),
            totalCapitulos = (documento.get("totalCapitulos") as? Number)?.toInt()?.takeIf { it > 0 }
        )
    }
}
