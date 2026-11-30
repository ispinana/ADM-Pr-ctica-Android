package edu.ucam.mangateka.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import edu.ucam.mangateka.data.model.Usuario
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(private val db: FirebaseFirestore) {
    suspend fun guardar(usuario: Usuario) {
        db.collection("usuarios").document(usuario.id).set(usuario).await()
    }

    suspend fun obtener(uid: String): Usuario? {
        val documento = db.collection("usuarios").document(uid).get().await()

        return documento.toObject(Usuario::class.java)
    }

    suspend fun actualizarNombre(uid: String, nombre: String) {
        db.collection("usuarios").document(uid).update("nombre", nombre).await()
    }
}