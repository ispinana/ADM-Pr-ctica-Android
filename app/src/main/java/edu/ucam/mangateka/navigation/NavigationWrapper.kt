package edu.ucam.mangateka.navigation

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import edu.ucam.mangateka.HomeScreen

import edu.ucam.mangateka.ui.auth.AuthForm
import edu.ucam.mangateka.ui.auth.AuthViewModel
import edu.ucam.mangateka.ui.auth.LoginScreen
import edu.ucam.mangateka.ui.auth.RegisterScreen

import edu.ucam.mangateka.ui.advanced.AdvancedFeaturesRoute
import edu.ucam.mangateka.ui.detail.MangaDetailScreen
import edu.ucam.mangateka.ui.favoritos.FavoritosScreen
import edu.ucam.mangateka.ui.historial.HistorialScreen
import edu.ucam.mangateka.ui.profile.ProfileScreen
import edu.ucam.mangateka.ui.catalog.DetalleCatalogoScreen
import edu.ucam.mangateka.ui.settings.GeneralSettingsRoute
import edu.ucam.mangateka.ui.settings.SettingsScreen
import edu.ucam.mangateka.viewmodel.CatalogoViewModel

@Composable
fun NavigationWrapper(
    authViewModel: AuthViewModel = hiltViewModel()
) {

    // Estado de autenticación
    val estado by authViewModel.estado.collectAsState()

    // Mantiene actualizado el estado dentro de los destinos
    val estadoActual by rememberUpdatedState(estado)

    // ========================================
    // COMPROBACIÓN INICIAL
    // ========================================

    if (estado.inicializando) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        return
    }

    // ========================================
    // SESIÓN ACTIVA SIN PERFIL
    // ========================================

    if (estado.sesionActiva && !estado.autenticado) {

        AuthForm(
            titulo = "Perfil no disponible",
            estado = estado
        ) {

            Text(
                if (estado.perfilPendiente)
                    "La cuenta todavía no tiene perfil."
                else
                    "No se ha podido recuperar el perfil."
            )

            Button(
                enabled = !estado.cargando,
                onClick = {
                    authViewModel.comprobarSesion()
                }
            ) {
                Text("Volver a intentar")
            }

            TextButton(
                enabled = !estado.cargando,
                onClick = {
                    authViewModel.cerrarSesion()
                }
            ) {
                Text("Cerrar sesión")
            }
        }

        return
    }

    // ========================================
    // NAVEGACIÓN
    // ========================================

    val uid = if (estado.autenticado)
        estado.usuario?.id
    else
        null

    // Recrear la navegación cuando cambia el usuario
    key(uid) {

        val navController = rememberNavController()

        val destinoInicial = if (uid != null)
            Routes.HOME
        else
            Routes.LOGIN

        NavHost(
            navController = navController,
            startDestination = destinoInicial
        ) {

            // ====================================
            // ZONA PÚBLICA
            // ====================================

            if (uid == null) {

                // LOGIN
                composable(Routes.LOGIN) {

                    LoginScreen(
                        estado = estadoActual,

                        onLogin = { email, password ->

                            authViewModel.iniciarSesion(
                                email,
                                password
                            )
                        },

                        onIrRegistro = {

                            authViewModel.limpiarMensajes()

                            navController.navigate(
                                Routes.REGISTER
                            ) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // REGISTRO
                composable(Routes.REGISTER) {

                    val volverLogin: () -> Unit = {
                        if (!estadoActual.cargando) {
                            authViewModel.limpiarMensajes()
                            navController.popBackStack()
                        }
                    }

                    BackHandler(
                        onBack = volverLogin
                    )

                    RegisterScreen(
                        estado = estadoActual,

                        onRegister = {
                                nombre,
                                email,
                                password,
                                confirmarPassword ->

                            authViewModel.registrar(
                                nombre,
                                email,
                                password,
                                confirmarPassword
                            )
                        },

                        onIrLogin = volverLogin
                    )
                }

            } else {

                // ================================
                // ZONA PRIVADA
                // ================================

                composable(Routes.HOME) {

                    HomeScreen(
                        abrirManga = { mangaId ->
                            navController.navigate(Routes.catalogoDetail(mangaId)) {
                                launchSingleTop = true
                            }
                        },
                        contenidoPerfil = {

                            ProfileScreen(
                                estado = estadoActual,

                                onAbrirAjustes = {
                                    navController.navigate(Routes.SETTINGS) {
                                        launchSingleTop = true
                                    }
                                },

                                onGuardarNombre = { nombre ->

                                    authViewModel.actualizarNombre(
                                        nombre
                                    )
                                },

                                onCerrarSesion = {

                                    authViewModel.cerrarSesion()
                                }
                            )
                        },
                        contenidoFavoritos = {
                            FavoritosScreen(
                                onMangaClick = { mangaId ->
                                    navController.navigate(Routes.mangaDetail(mangaId))
                                }
                            )
                        },
                        contenidoHistorial = {
                            HistorialScreen(
                                onMangaClick = { mangaId ->
                                    navController.navigate(Routes.mangaDetail(mangaId))
                                }
                            )
                        }
                    )
                }

                composable(
                    route = Routes.MANGA_DETAIL_ROUTE,
                    arguments = listOf(navArgument(Routes.MANGA_ID) { type = NavType.StringType })
                ) { entrada ->
                    val mangaId = requireNotNull(entrada.arguments?.getString(Routes.MANGA_ID))
                    val inicio = remember(entrada) { navController.getBackStackEntry(Routes.HOME) }
                    val catalogoViewModel: CatalogoViewModel = hiltViewModel(inicio)

                    DetalleCatalogoScreen(
                        mangaId = mangaId,
                        viewModel = catalogoViewModel,
                        volver = { navController.popBackStack() }
                    )
                }

                composable(Routes.FAVORITOS) {
                    FavoritosScreen(
                        onMangaClick = { mangaId ->
                            navController.navigate(Routes.mangaDetail(mangaId))
                        }
                    )
                }

                composable(Routes.HISTORIAL) {
                    HistorialScreen(
                        onMangaClick = { mangaId ->
                            navController.navigate(Routes.mangaDetail(mangaId))
                        }
                    )
                }

                composable(
                    route = Routes.LIBRARY_DETAIL_ROUTE,
                    arguments = listOf(navArgument(Routes.MANGA_ID) { type = NavType.StringType })
                ) { entrada ->
                    val mangaId = requireNotNull(entrada.arguments?.getString(Routes.MANGA_ID))
                    MangaDetailScreen(
                        mangaId = mangaId,
                        onVolver = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onGeneralSettingsClick = {
                            navController.navigate(Routes.GENERAL_SETTINGS)
                        },
                        onAdvancedFeaturesClick = {
                            navController.navigate(Routes.ADVANCED_FEATURES)
                        }
                    )
                }

                composable(Routes.GENERAL_SETTINGS) {
                    GeneralSettingsRoute(onBack = { navController.popBackStack() })
                }

                composable(Routes.ADVANCED_FEATURES) {
                    AdvancedFeaturesRoute(onBack = { navController.popBackStack() })
                }

                // Aquí se incorporarán los futuros
                // destinos privados de la aplicación.
            }
        }
    }
}
