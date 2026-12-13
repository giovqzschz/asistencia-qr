package com.alan.asistenciaqr.ui.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alan.asistenciaqr.domain.model.User

/**
 * Pantalla del admin. Muestra el QR del día para que los empleados lo
 * escaneen, la lista de empleados y quién ya registró asistencia hoy.
 * No genera reportes en PDF ni exporta archivos: el resumen es en
 * pantalla, a propósito, para mantener el proyecto ligero.
 */
@Composable
fun AdminScreen(
    usuario: User,
    onCerrarSesion: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val empleados by viewModel.empleados.collectAsState()
    val asistenciasHoy by viewModel.asistenciasHoy.collectAsState()
    val qrImage = rememberQrImageBitmap(viewModel.codigoDelDia)
    val sinEntrada = viewModel.empleadosSinEntradaHoy()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Panel del administrador", style = MaterialTheme.typography.titleLarge)
        Text("Hola, ${usuario.nombre}")
        Spacer(Modifier.height(16.dp))

        Text("QR del día — muéstralo a los empleados", style = MaterialTheme.typography.titleMedium)
        Image(
            bitmap = qrImage,
            contentDescription = "Código QR del día para registrar asistencia",
            modifier = Modifier.size(220.dp).padding(8.dp)
        )
        Text(viewModel.codigoDelDia, style = MaterialTheme.typography.bodySmall)
        Text("Este código solo sirve hoy.")

        Spacer(Modifier.height(16.dp))
        Text(
            "Asistencias de hoy: ${asistenciasHoy.size}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        if (sinEntrada.isNotEmpty()) {
            Text(
                "Sin entrada hoy: ${sinEntrada.joinToString { it.nombre }}",
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(asistenciasHoy) { registro ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${registro.empleadoNombre} — ${registro.tipo} ${registro.hora}")
                        Text("Fecha: ${registro.fecha}")
                    }
                }
            }
            items(empleados) { empleado ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(empleado.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("${empleado.puesto} · ${empleado.email}")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}
