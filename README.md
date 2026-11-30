# VANTA · Work Network

App Android (Kotlin + Jetpack Compose) que conecta a personas que necesitan resolver una tarea urgente con personas que buscan ingresos por medio tiempo o encargos ocasionales. Ejercicio A3.1 – Consumo de datos mediante APIs.

## API externa utilizada
**Nominatim (OpenStreetMap)** – `https://nominatim.openstreetmap.org/search`
Al publicar un trabajo, el solicitante escribe una dirección o zona; la API devuelve nombre, latitud y longitud, que se guardan con el trabajo y permiten abrirlo en un mapa.
Cumple la política de uso: `User-Agent` propio, búsquedas solo bajo demanda (botón, sin autocompletado) y atribución a OpenStreetMap.

## Tecnologías
Kotlin · Jetpack Compose (Material 3) · Room · Retrofit + Gson + OkHttp · Coil · ViewModel + StateFlow

## Roles (login de demostración)
| Rol | Qué hace |
|---|---|
| Solicitante | Publica trabajos (con ubicación vía API), ve su estado y confirma que se completó |
| Trabajador | Explora y filtra trabajos, solicita, marca como terminado |
| Coordinador | Aprueba/rechaza publicaciones, revisa candidatos y asigna |

Flujo: `PENDIENTE → APROBADO → ASIGNADO → FINALIZADO → COMPLETADO` (o `RECHAZADO`).

## Cómo ejecutarla
1. Abrir la carpeta `vanta` con **Android Studio** (Ladybug o superior, JDK 17).
2. Esperar a que Gradle sincronice (descarga dependencias; requiere internet).
3. Ejecutar en un emulador o dispositivo (Android 8.0 / API 26 o superior) **con internet**.

Probar el flujo completo: entrar como Solicitante → Publicar (buscar ubicación) → salir → Coordinador → Aprobar → salir → Trabajador → Solicitar → Coordinador → Asignar → Trabajador → Marcar terminado → Solicitante → Confirmar.

## Estructura
```
app/src/main/java/com/vanta/app/
├── MainActivity.kt
├── data/   Data.kt (Room: entidades, DAO, BD, datos de ejemplo) · Nominatim.kt (Retrofit)
└── ui/     Theme · Components · LoginScreen · Screens · JobDetailScreen · VantaApp · VantaViewModel
```

## Notas
- Usuarios y trabajos de la demostración son ficticios.
- Las fotos de las tarjetas se cargan por internet (loremflickr.com, por palabra clave); sin conexión se muestra un fondo con el ícono de la categoría.
