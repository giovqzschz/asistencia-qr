package com.alan.asistenciaqr.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.alan.asistenciaqr.domain.model.Attendance
import com.alan.asistenciaqr.domain.model.AttendanceType
import java.time.LocalDate

/**
 * Tabla `asistencias` en Room.
 * La fecha se guarda como texto ISO ("2026-11-25") para poder filtrar
 * con una consulta SQL sencilla por fecha, sin conversores de tipos.
 */
@Entity(tableName = "asistencias")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val empleadoId: String,
    val empleadoNombre: String,
    val fecha: String,
    val tipo: String,
    val hora: String,
    val latitud: Double? = null,
    val longitud: Double? = null
) {
    fun toDomain(): Attendance = Attendance(
        id = id,
        empleadoId = empleadoId,
        empleadoNombre = empleadoNombre,
        fecha = LocalDate.parse(fecha),
        tipo = AttendanceType.valueOf(tipo),
        hora = hora,
        latitud = latitud,
        longitud = longitud
    )

    companion object {
        fun fromDomain(attendance: Attendance): AttendanceRecord = AttendanceRecord(
            id = attendance.id,
            empleadoId = attendance.empleadoId,
            empleadoNombre = attendance.empleadoNombre,
            fecha = attendance.fecha.toString(),
            tipo = attendance.tipo.name,
            hora = attendance.hora,
            latitud = attendance.latitud,
            longitud = attendance.longitud
        )
    }
}
