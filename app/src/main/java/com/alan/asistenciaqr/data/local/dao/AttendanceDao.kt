package com.alan.asistenciaqr.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.alan.asistenciaqr.data.local.entity.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert
    suspend fun insert(record: AttendanceRecord): Long

    /** Todas las asistencias, de la más reciente a la más antigua. */
    @Query("SELECT * FROM asistencias ORDER BY fecha DESC, hora DESC")
    fun getAll(): Flow<List<AttendanceRecord>>

    /** Asistencias de un empleado en un día concreto ("2026-11-25"). */
    @Query("SELECT * FROM asistencias WHERE empleadoId = :empleadoId AND fecha = :fecha ORDER BY hora ASC")
    fun getByEmployeeAndDate(empleadoId: String, fecha: String): Flow<List<AttendanceRecord>>

    /** Asistencias de todos los empleados en un día concreto. */
    @Query("SELECT * FROM asistencias WHERE fecha = :fecha ORDER BY hora ASC")
    fun getByDate(fecha: String): Flow<List<AttendanceRecord>>

    /** ¿Ya registró este empleado este tipo (ENTRADA/SALIDA) en esta fecha? */
    @Query("SELECT COUNT(*) FROM asistencias WHERE empleadoId = :empleadoId AND fecha = :fecha AND tipo = :tipo")
    suspend fun countByEmployeeDateAndType(empleadoId: String, fecha: String, tipo: String): Int
}
