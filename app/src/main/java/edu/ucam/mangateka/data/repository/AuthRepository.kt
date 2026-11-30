package edu.ucam.mangateka.data.repository

import com.google.firebase.auth.FirebaseAuth
import edu.ucam.mangateka.data.model.Usuario
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(private val auth: FirebaseAuth, private val userRepository: UserRepository) {
    val uidActual: String? get() = auth.currentUser?.uid

    suspend fun iniciarSesion(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun registrar(nombre: String, email: String, password: String) {
        val resultado = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = resultado.user?.uid?: error("No se puedo crear el usuario")
        val usuario = Usuario(id = uid, email = email, nombre = nombre)

        userRepository.guardar(usuario)
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    suspend fun obtenerPerfilActual(): Usuario? {
        val uid = uidActual ?: return null

        return userRepository.obtener(uid)
    }

    suspend fun actualizarNombre(nombre: String) {
        val uid = uidActual?: error("No hay sesión iniciada")

        userRepository.actualizarNombre(uid, nombre)
    }
}