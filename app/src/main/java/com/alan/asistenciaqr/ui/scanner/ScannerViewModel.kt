package com.alan.asistenciaqr.ui.scanner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alan.asistenciaqr.data.local.AppDatabase
import com.alan.asistenciaqr.data.repository.AttendanceRepository
import com.alan.asistenciaqr.data.repository.QrCode
import com.alan.asistenciaqr.domain.model.Attendance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado que observa la pantalla del escáner. */
data class ScannerUiState(
    val mensaje: String? = null,
    val esError: Boolean = false,
    val ultimoRegistro: Attendance? = null,
    val procesando: Boolean = false
)

class ScannerViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = AttendanceRepository(database.attendanceDao(), database.employeeDao())

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    /**
     * Se llama una sola vez por cada QR leído (la pantalla evita reenviar
     * el mismo código varias veces seguidas). Primero valida que el QR sea
     * el del día; si no lo es, no se guarda nada.
     */
    fun onCodigoEscaneado(codigo: String, usuarioId: String, usuarioNombre: String, latitud: Double?, longitud: Double?) {
        if (_uiState.value.procesando) return
        // La cámara sigue viendo el mismo QR: si ya mostramos un mensaje,
        // no volvemos a registrar hasta que el usuario pulse "Escanear de nuevo".
        if (_uiState.value.mensaje != null) return
        if (!QrCode.esValidoHoy(codigo)) {
            _uiState.value = ScannerUiState(
                mensaje = "Ese código QR no es el de hoy. Pide al admin que te muestre el QR del día.",
                esError = true
            )
            return
        }
        _uiState.value = ScannerUiState(procesando = true)
        viewModelScope.launch {
            val resultado = repository.registerAttendance(usuarioId, usuarioNombre, latitud, longitud)
            _uiState.value = resultado.fold(
                onSuccess = { registro ->
                    val tipo = if (registro.tipo.name == "ENTRADA") "Entrada" else "Salida"
                    ScannerUiState(
                        mensaje = "$tipo registrada a las ${registro.hora}. ¡Que tengas buen día!",
                        ultimoRegistro = registro
                    )
                },
                onFailure = { error ->
                    ScannerUiState(mensaje = error.message ?: "No se pudo registrar la asistencia.", esError = true)
                }
            )
        }
    }

    /** Permite escanear de nuevo después de mostrar el mensaje. */
    fun permitirNuevoEscaneo() {
        _uiState.value = ScannerUiState()
    }
}
