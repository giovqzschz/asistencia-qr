package com.alan.asistenciaqr.data.repository

import java.time.LocalDate

/**
 * El código QR del día. Es un texto sencillo, no un secreto:
 * "ASISTENCIA-QR-2026-11-25". Cambia cada día, así un QR de ayer
 * no sirve para registrar asistencia hoy.
 *
 * En una app real, este código lo generaría el servidor y llevaría
 * una firma; aquí basta para demostrar el flujo completo.
 */
object QrCode {
    fun codigoDelDia(fecha: LocalDate = LocalDate.now()): String =
        "ASISTENCIA-QR-$fecha"

    fun esValidoHoy(codigoEscaneado: String?): Boolean {
        if (codigoEscaneado.isNullOrBlank()) return false
        return codigoEscaneado.trim() == codigoDelDia()
    }
}
