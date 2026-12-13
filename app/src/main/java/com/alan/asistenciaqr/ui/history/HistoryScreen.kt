package com.alan.asistenciaqr.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alan.asistenciaqr.domain.model.User

/**
 * Historial de asistencias con filtro por fecha.
 * El empleado ve los registros del día seleccionado; el resumen cuenta
 * cuántos días, entradas y salidas hay en esa fecha.
 * (El filtro por empleado lo tiene el admin en su propia pantalla.)
 */
@Composable
fun HistoryScreen(
    usuario: User,
    onVolver: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val fecha by viewModel.fechaSeleccionada.collectAsState()
    val registros by viewModel.registros.collectAsState()
    val resumen by viewModel.resumen.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Historial de asistencias", style = MaterialTheme.typography.titleLarge)
        Text("Usuario: ${usuario.nombre}")
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { viewModel.irAlDiaAnterior() }) { Text("‹ Día anterior") }
            OutlinedButton(onClick = { viewModel.irAHoy() }) { Text("Hoy") }
            OutlinedButton(onClick = { viewModel.irAlDiaSiguiente() }) { Text("Día siguiente ›") }
        }
        Spacer(Modifier.height(8.dp))
        Text("Fecha: $fecha", style = MaterialTheme.typography.titleMedium)
        Text("Días presentes: ${resumen.diasPresentes} · Entradas: ${resumen.totalEntradas} · Salidas: ${resumen.totalSalidas}")

        Spacer(Modifier.height(12.dp))
        if (registros.isEmpty()) {
            Text("No hay registros en esta fecha.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(registros) { registro ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${registro.tipo} — ${registro.hora}", style = MaterialTheme.typography.titleMedium)
                            Text(registro.empleadoNombre)
                            Text("Fecha: ${registro.fecha}")
                            if (registro.latitud != null && registro.longitud != null) {
                                Text("Ubicación: ${registro.latitud}, ${registro.longitud}")
                            } else {
                                Text("Ubicación: no registrada")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
