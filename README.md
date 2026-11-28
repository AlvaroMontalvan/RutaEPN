# RutaEPN

App Android nativa (Kotlin, Material Components) para compartir carro al campus.
CRUD de viajes **en memoria**: los datos se pierden al cerrar la app.

## Abrir
Android Studio → Open → carpeta `RutaEPN` → esperar el Gradle Sync → Run.
Requiere JDK 17. minSdk 24, compileSdk 34.

Video del flujo: [demo/RutaEPN_demo.mp4](demo/RutaEPN_demo.mp4)

## Qué hace
- **Listar:** Inicio muestra los viajes ordenados por hora; chips Todos / Norte / Sur / Valles filtran por zona; la pestaña Viajes muestra solo los tuyos.
- **Crear:** botón "Ofrecer viaje" (origen, zona, hora, cupos 1–6, punto de encuentro, con validación).
- **Leer:** al tocar una tarjeta se abre el detalle.
- **Editar / Eliminar:** solo en tus viajes, desde la barra superior del detalle (eliminar pide confirmación).
- **Solicitar cupo:** en viajes de otros descuenta un cupo; "Cancelar solicitud" lo devuelve.

## Estructura
- `model/Viaje.kt`: entidad y utilidades de formato.
- `data/ViajeRepository.kt`: lista en memoria con crear, listar, obtener, actualizar, eliminar, solicitarCupo y cancelarSolicitud.
- `ui/`: MainActivity, ViajeAdapter (RecyclerView), ViajeFormActivity, ViajeDetalleActivity.
