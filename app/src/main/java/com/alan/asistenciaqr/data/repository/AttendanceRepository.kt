package com.alan.asistenciaqr.data.repository

import com.alan.asistenciaqr.data.local.dao.AttendanceDao
import com.alan.asistenciaqr.data.local.dao.EmployeeDao
import com.alan.asistenciaqr.data.local.entity.AttendanceRecord
import com.alan.asistenciaqr.data.local.entity.Employee
import com.alan.asistenciaqr.domain.model.Attendance
import com.alan.asistenciaqr.domain.model.AttendanceType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Repositorio: la única clase que habla con Room.
 * Las pantallas y los ViewModels nunca tocan el DAO directamente.
 * Así, si mañana la fuente cambia a una API, solo cambia este archivo.
 */
class AttendanceRepository(
    private val attendanceDao: AttendanceDao,
    private val employeeDao: EmployeeDao
) {
    private val horaFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun getAllAttendances(): Flow<List<Attendance>> =
        attendanceDao.getAll().map { lista -> lista.map { it.toDomain() } }

    fun getAttendancesByDate(fecha: LocalDate): Flow<List<Attendance>> =
        attendanceDao.getByDate(fecha.toString()).map { lista -> lista.map { it.toDomain() } }

    fun getEmployees(): Flow<List<Employee>> = employeeDao.getAll()

    /**
     * Registra una entrada o una salida.
     * Regla de negocio: si el empleado aún no tiene ENTRADA hoy, se registra
     * ENTRADA; si ya tiene entrada, se registra SALIDA; si ya tiene las dos,
     * devuelve un error y no guarda nada.
     */
    suspend fun registerAttendance(
        userId: String,
        userName: String,
        latitud: Double?,
        longitud: Double?
    ): Result<Attendance> {
        val hoy = LocalDate.now()
        val fechaTexto = hoy.toString()
        val entradas = attendanceDao.countByEmployeeDateAndType(userId, fechaTexto, AttendanceType.ENTRADA.name)
        val salidas = attendanceDao.countByEmployeeDateAndType(userId, fechaTexto, AttendanceType.SALIDA.name)

        val tipo = when {
            entradas == 0 -> AttendanceType.ENTRADA
            salidas == 0 -> AttendanceType.SALIDA
            else -> return Result.failure(IllegalStateException("Ya registraste entrada y salida hoy."))
        }

        val attendance = Attendance(
            empleadoId = userId,
            empleadoNombre = userName,
            fecha = hoy,
            tipo = tipo,
            hora = LocalTime.now().format(horaFormatter),
            latitud = latitud,
            longitud = longitud
        )
        val id = attendanceDao.insert(AttendanceRecord.fromDomain(attendance))
        return Result.success(attendance.copy(id = id))
    }
}
