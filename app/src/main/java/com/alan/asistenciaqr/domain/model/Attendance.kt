package com.alan.asistenciaqr.domain.model

import java.time.LocalDate

/** Entrada o salida. Un empleado tiene como máximo una entrada y una salida por día. */
enum class AttendanceType { ENTRADA, SALIDA }

/** Un registro de asistencia, tal como lo ve la UI. La entidad de Room es [AttendanceRecord]. */
data class Attendance(
    val id: Long = 0,
    val empleadoId: String,
    val empleadoNombre: String,
    val fecha: LocalDate,
    val tipo: AttendanceType,
    /** Hora en formato "08:02". Se guarda como texto para no depender de zonas horarias. */
    val hora: String,
    /** Ubicación opcional: solo se guarda si el empleado dio el permiso. */
    val latitud: Double? = null,
    val longitud: Double? = null
)

/** Resumen que muestra la pantalla de Historial. */
data class AttendanceSummary(
    val diasPresentes: Int,
    val totalEntradas: Int,
    val totalSalidas: Int
)
