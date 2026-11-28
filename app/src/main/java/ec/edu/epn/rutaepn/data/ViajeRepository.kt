package ec.edu.epn.rutaepn.data

import ec.edu.epn.rutaepn.model.Viaje
import ec.edu.epn.rutaepn.model.Zona

/**
 * Almacén en memoria. Los datos viven solo mientras el proceso de la app
 * está activo: no hay base de datos ni archivos.
 */
object ViajeRepository {

    const val USUARIO = "Yo"

    private val viajes = mutableListOf<Viaje>()
    private var siguienteId = 1L

    init {
        crearInterno("Carlos M.", "Cumbayá", Zona.VALLES, "07:00", 2, "Parque de Cumbayá", false)
        crearInterno("Daniela R.", "Los Chillos", Zona.VALLES, "07:30", 1, "Centro Comercial San Luis", false)
        crearInterno("Mateo S.", "Carapungo", Zona.NORTE, "06:50", 3, "Terminal de Carapungo", false)
        crearInterno("Valeria P.", "Calderón", Zona.NORTE, "07:15", 2, "Plaza de Calderón", false)
    }

    // ---- Read ----

    fun listar(zona: Zona? = null, soloMios: Boolean = false): List<Viaje> =
        viajes
            .filter { (zona == null || it.zona == zona) && (!soloMios || it.esMio) }
            .sortedBy { it.hora }

    fun obtener(id: Long): Viaje? = viajes.firstOrNull { it.id == id }

    // ---- Create ----

    fun crear(
        origen: String,
        zona: Zona,
        hora: String,
        cupos: Int,
        puntoEncuentro: String
    ): Viaje = crearInterno(USUARIO, origen.trim(), zona, hora, cupos, puntoEncuentro.trim(), true)

    private fun crearInterno(
        conductor: String,
        origen: String,
        zona: Zona,
        hora: String,
        cupos: Int,
        puntoEncuentro: String,
        esMio: Boolean
    ): Viaje {
        val viaje = Viaje(siguienteId++, conductor, origen, zona, hora, cupos, puntoEncuentro, esMio)
        viajes.add(viaje)
        return viaje
    }

    // ---- Update ----

    /** Reemplaza el viaje con el mismo id. Devuelve false si no existe. */
    fun actualizar(viaje: Viaje): Boolean {
        val indice = viajes.indexOfFirst { it.id == viaje.id }
        if (indice < 0) return false
        viajes[indice] = viaje
        return true
    }

    /** Descuenta un cupo. Falla si el viaje es propio, no tiene cupos o ya se solicitó. */
    fun solicitarCupo(id: Long): Boolean {
        val viaje = obtener(id) ?: return false
        if (viaje.esMio || viaje.solicitado || viaje.cupos == 0) return false
        return actualizar(viaje.copy(cupos = viaje.cupos - 1, solicitado = true))
    }

    /** Devuelve el cupo si había una solicitud activa. */
    fun cancelarSolicitud(id: Long): Boolean {
        val viaje = obtener(id) ?: return false
        if (!viaje.solicitado) return false
        return actualizar(viaje.copy(cupos = viaje.cupos + 1, solicitado = false))
    }

    // ---- Delete ----

    fun eliminar(id: Long): Boolean = viajes.removeAll { it.id == id }
}
