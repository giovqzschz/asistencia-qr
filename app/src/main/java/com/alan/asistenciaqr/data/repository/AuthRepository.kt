package com.alan.asistenciaqr.data.repository

import com.alan.asistenciaqr.domain.model.User
import com.alan.asistenciaqr.domain.model.UserRole

/**
 * Login simulado, sin backend y sin contraseñas reales.
 * En una app de empresa esto se sustituiría por una llamada a la API
 * de autenticación; aquí basta para demostrar roles y navegación.
 *
 * Usuarios de prueba (también están en el README):
 * - ana@empresa.com / 1234        -> Empleado (Ana López, E001)
 * - admin@empresa.com / admin123  -> Admin (Carlos Admin)
 */
class AuthRepository {

    private data class Cuenta(val user: User, val password: String)

    private val cuentas = listOf(
        Cuenta(User("E001", "Ana López", "ana@empresa.com", UserRole.EMPLEADO), "1234"),
        Cuenta(User("E002", "Bruno Díaz", "bruno@empresa.com", UserRole.EMPLEADO), "1234"),
        Cuenta(User("ADMIN", "Carlos Admin", "admin@empresa.com", UserRole.ADMIN), "admin123")
    )

    /** Devuelve el usuario si el email y la contraseña coinciden, o null si no. */
    fun login(email: String, password: String): User? {
        val limpio = email.trim().lowercase()
        return cuentas.firstOrNull { it.user.email == limpio && it.password == password }?.user
    }
}
