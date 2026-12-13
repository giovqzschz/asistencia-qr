package com.alan.asistenciaqr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.alan.asistenciaqr.domain.model.User
import com.alan.asistenciaqr.domain.model.UserRole
import com.alan.asistenciaqr.ui.navigation.AppNavigation
import com.alan.asistenciaqr.ui.navigation.Routes
import com.alan.asistenciaqr.ui.theme.AsistenciaQRTheme

/**
 * Única Activity de la app. Toda la UI es Compose y se navega con
 * Navigation Compose; no hay Fragments ni Activities secundarias.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AsistenciaQRTheme {
                val navController = rememberNavController()
                var usuarioActual by remember { mutableStateOf<User?>(null) }

                AppNavigation(
                    navController = navController,
                    usuarioActual = usuarioActual,
                    onLoginExitoso = { usuario ->
                        usuarioActual = usuario
                        // Cada rol tiene su pantalla principal.
                        val destino = if (usuario.role == UserRole.ADMIN) Routes.ADMIN else Routes.ESCANER
                        navController.navigate(destino) {
                            // Limpia el login del historial: atrás no vuelve al login.
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onCerrarSesion = {
                        usuarioActual = null
                        navController.navigate(Routes.LOGIN) {
                            // Limpia toda la pila hasta el destino inicial
                            // (el login) y vuelve a crearlo.
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
