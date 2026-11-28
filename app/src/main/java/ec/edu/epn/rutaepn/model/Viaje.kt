package ec.edu.epn.rutaepn.model

import java.util.Locale

enum class Zona(val etiqueta: String) {
    NORTE("Norte"),
    SUR("Sur"),
    VALLES("Valles")
}

data class Viaje(
    val id: Long,
    val conductor: String,
    val origen: String,
    val zona: Zona,
    /** Hora de salida en formato 24 h, "HH:mm". */
    val hora: String,
    val cupos: Int,
    val puntoEncuentro: String,
    /** true si el viaje lo publicó el usuario de la app. */
    val esMio: Boolean = false,
    /** true si el usuario ya solicitó un cupo en este viaje. */
    val solicitado: Boolean = false
)

fun formatearHora(hora: String): String {
    val partes = hora.split(":")
    val h = partes[0].toInt()
    val m = partes[1].toInt()
    val sufijo = if (h < 12) "am" else "pm"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format(Locale.US, "%d:%02d %s", h12, m, sufijo)
}

fun textoCupos(cupos: Int): String = when (cupos) {
    0 -> "Sin cupos"
    1 -> "1 cupo"
    else -> "$cupos cupos"
}
