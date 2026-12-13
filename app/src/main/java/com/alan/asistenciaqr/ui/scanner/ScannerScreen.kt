package com.alan.asistenciaqr.ui.scanner

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alan.asistenciaqr.domain.model.User
import com.google.android.gms.location.LocationServices
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage

/**
 * Pantalla principal del empleado: apunta la cámara al QR del día y
 * registra entrada o salida. La ubicación es opcional y solo se lee
 * si el usuario concedió el permiso; sin permiso, el registro se
 * guarda igual, con latitud y longitud en null.
 */
@SuppressLint("MissingPermission")
@Composable
fun ScannerScreen(
    usuario: User,
    onVerHistorial: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: ScannerViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var tienePermisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var ubicacion by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> tienePermisoCamara = concedido }

    val permisoUbicacionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            // getLastLocation puede devolver null si el GPS nunca se ha usado:
            // en ese caso simplemente se registra sin ubicación.
            LocationServices.getFusedLocationProviderClient(context).lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) ubicacion = location.latitude to location.longitude
                }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Hola, ${usuario.nombre}", style = MaterialTheme.typography.titleLarge)
        Text("Escanea el QR del día para registrar tu asistencia")
        Spacer(Modifier.height(16.dp))

        if (!tienePermisoCamara) {
            Text("Necesitas dar permiso de cámara para escanear el QR.")
            Spacer(Modifier.height(12.dp))
            Button(onClick = { permisoCamaraLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Dar permiso de cámara")
            }
        } else {
            // La vista de cámara es de Android (PreviewView), no de Compose,
            // por eso se incrusta con AndroidView.
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val analizador = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (mediaImage != null) {
                                        val imagen = InputImage.fromMediaImage(
                                            mediaImage, imageProxy.imageInfo.rotationDegrees
                                        )
                                        BarcodeScanning.getClient().process(imagen)
                                            .addOnSuccessListener { codigos ->
                                                val codigo = codigos.firstOrNull()?.rawValue
                                                if (codigo != null) {
                                                    viewModel.onCodigoEscaneado(
                                                        codigo, usuario.id, usuario.nombre,
                                                        ubicacion?.first, ubicacion?.second
                                                    )
                                                }
                                            }
                                            .addOnCompleteListener { imageProxy.close() }
                                    } else {
                                        imageProxy.close()
                                    }
                                }
                            }
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                analizador
                            )
                        } catch (_: Exception) {
                            // Si la cámara está ocupada por otra app, la pantalla
                            // muestra el error de abajo en vez de cerrarse.
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxWidth().height(320.dp)
            )
        }

        uiState.mensaje?.let { mensaje ->
            Spacer(Modifier.height(12.dp))
            Text(
                mensaje,
                color = if (uiState.esError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { viewModel.permitirNuevoEscaneo() }) {
                Text("Escanear de nuevo")
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { permisoUbicacionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Activar ubicación (opcional)") }
            OutlinedButton(onClick = onVerHistorial, modifier = Modifier.fillMaxWidth()) {
                Text("Ver mi historial")
            }
            OutlinedButton(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar sesión")
            }
        }
    }
}
