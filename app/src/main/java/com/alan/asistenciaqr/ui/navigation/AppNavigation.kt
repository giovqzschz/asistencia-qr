package com.alan.asistenciaqr.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.alan.asistenciaqr.domain.model.User
import com.alan.asistenciaqr.ui.admin.AdminScreen
import com.alan.asistenciaqr.ui.history.HistoryScreen
import com.alan.asistenciaqr.ui.login.LoginScreen
import com.alan.asistenciaqr.ui.scanner.ScannerScreen

/**
 * Rutas de la app. Son objetos simples, no strings sueltos por el código:
 * si una ruta cambia, solo se cambia aquí.
 */
object Routes {
    const val LOGIN = "login"
    const val ESCANER = "escaner"
    const val HISTORIAL = "historial"
    const val ADMIN = "admin"
}

/**
 * El usuario que inició sesión vive en MainActivity y se pasa a las
 * pantallas que lo necesitan. Es un estado en memoria: al cerrar la app
 * hay que volver a iniciar sesión. Para un portafolio es suficiente y
 * evita guardar sesiones en disco sin cifrar.
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    usuarioActual: User?,
    onLoginExitoso: (User) -> Unit,
    onCerrarSesion: () -> Unit
) {
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginExitoso = onLoginExitoso)
        }
        composable(Routes.ESCANER) {
            val usuario = usuarioActual
            if (usuario != null) {
                ScannerScreen(
                    usuario = usuario,
                    onVerHistorial = { navController.navigate(Routes.HISTORIAL) },
                    onCerrarSesion = onCerrarSesion
                )
            }
        }
        composable(Routes.HISTORIAL) {
            val usuario = usuarioActual
            if (usuario != null) {
                HistoryScreen(
                    usuario = usuario,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.ADMIN) {
            val usuario = usuarioActual
            if (usuario != null) {
                AdminScreen(
                    usuario = usuario,
                    onCerrarSesion = onCerrarSesion
                )
            }
        }
    }
}
