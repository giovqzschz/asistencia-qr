package com.alan.asistenciaqr.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla `empleados`. Es solo un catálogo local para que el admin vea
 * a quién le falta registrar asistencia. No guarda contraseñas.
 */
@Entity(tableName = "empleados")
data class Employee(
    @PrimaryKey val id: String,
    val nombre: String,
    val email: String,
    val puesto: String
)
