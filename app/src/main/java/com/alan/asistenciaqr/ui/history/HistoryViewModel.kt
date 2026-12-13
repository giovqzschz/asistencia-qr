package com.alan.asistenciaqr.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alan.asistenciaqr.data.local.AppDatabase
import com.alan.asistenciaqr.data.repository.AttendanceRepository
import com.alan.asistenciaqr.domain.model.Attendance
import com.alan.asistenciaqr.domain.model.AttendanceSummary
import com.alan.asistenciaqr.domain.model.AttendanceType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

// flatMapLatest sigue marcado como API experimental en coroutines:
// sin este OptIn el proyecto no compila.
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = AttendanceRepository(database.attendanceDao(), database.employeeDao())

    private val _fechaSeleccionada = MutableStateFlow(LocalDate.now())
    val fechaSeleccionada: StateFlow<LocalDate> = _fechaSeleccionada.asStateFlow()

    private val _registros = MutableStateFlow<List<Attendance>>(emptyList())
    val registros: StateFlow<List<Attendance>> = _registros.asStateFlow()

    private val _resumen = MutableStateFlow(AttendanceSummary(0, 0, 0))
    val resumen: StateFlow<AttendanceSummary> = _resumen.asStateFlow()

    init {
        viewModelScope.launch {
            // flatMapLatest: cuando cambia la fecha, se cancela la
            // suscripción anterior a Room y se empieza la del nuevo día.
            // Sin esto, cambiar de fecha no recargaría la lista.
            _fechaSeleccionada.flatMapLatest { fecha ->
                repository.getAttendancesByDate(fecha)
            }.collect { lista ->
                _registros.value = lista
                _resumen.value = AttendanceSummary(
                    diasPresentes = lista.map { it.fecha }.distinct().size,
                    totalEntradas = lista.count { it.tipo == AttendanceType.ENTRADA },
                    totalSalidas = lista.count { it.tipo == AttendanceType.SALIDA }
                )
            }
        }
    }

    fun cambiarFecha(nuevaFecha: LocalDate) {
        _fechaSeleccionada.value = nuevaFecha
    }

    fun irAlDiaAnterior() = cambiarFecha(_fechaSeleccionada.value.minusDays(1))
    fun irAlDiaSiguiente() = cambiarFecha(_fechaSeleccionada.value.plusDays(1))
    fun irAHoy() = cambiarFecha(LocalDate.now())
}
