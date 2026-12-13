package com.alan.asistenciaqr.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alan.asistenciaqr.data.local.AppDatabase
import com.alan.asistenciaqr.data.local.entity.Employee
import com.alan.asistenciaqr.data.repository.AttendanceRepository
import com.alan.asistenciaqr.data.repository.QrCode
import com.alan.asistenciaqr.domain.model.Attendance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = AttendanceRepository(database.attendanceDao(), database.employeeDao())

    /** Código QR del día que los empleados deben escanear. */
    val codigoDelDia: String = QrCode.codigoDelDia(LocalDate.now())

    private val _empleados = MutableStateFlow<List<Employee>>(emptyList())
    val empleados: StateFlow<List<Employee>> = _empleados.asStateFlow()

    private val _asistenciasHoy = MutableStateFlow<List<Attendance>>(emptyList())
    val asistenciasHoy: StateFlow<List<Attendance>> = _asistenciasHoy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getEmployees().collect { _empleados.value = it }
        }
        viewModelScope.launch {
            repository.getAttendancesByDate(LocalDate.now()).collect { _asistenciasHoy.value = it }
        }
    }

    /** Empleados que aún no registraron entrada hoy. */
    fun empleadosSinEntradaHoy(): List<Employee> {
        val conEntrada = _asistenciasHoy.value.map { it.empleadoId }.toSet()
        return _empleados.value.filter { it.id !in conEntrada }
    }
}
