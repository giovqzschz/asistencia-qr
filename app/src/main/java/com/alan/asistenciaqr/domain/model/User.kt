package com.alan.asistenciaqr.domain.model

/** Rol dentro de la empresa. Decide qué pantallas ve cada persona. */
enum class UserRole { EMPLEADO, ADMIN }

/** Usuario del login simulado. No hay backend: los usuarios viven en [AuthRepository]. */
data class User(
    val id: String,
    val nombre: String,
    val email: String,
    val role: UserRole
)
