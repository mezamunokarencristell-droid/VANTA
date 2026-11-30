# Bitácora – Ejercicio A3.1 · Consumo de datos mediante APIs

**Materia:** Desarrollo de aplicaciones Android  **App:** VANTA (Work Network)
**Alumno:** ________  **Fecha:** ________

## 1. Investigación de APIs
- Se buscaron APIs públicas gratuitas que aportaran valor a una app de trabajos rápidos.
- **Elegida:** Nominatim (OpenStreetMap): geocodificación de direcciones, sin API key, respuesta JSON.
- Motivo: en trabajos de medio tiempo la ubicación es clave (no solo importa el pago, también qué tan lejos queda).

## 2. Decisión de la app
- App: VANTA, central de trabajos rápidos con 3 roles (solicitante, trabajador, coordinador).
- Tecnología: Kotlin + Jetpack Compose; Room para datos locales; Retrofit para la API.
- Alcance: versión básica completa (login por roles, publicar, solicitar, panel del coordinador, estados e historial).

## 3. Proyecto e ícono
- Nombre: VANTA. Paquete: `com.vanta.app`.
- Ícono adaptativo: "V" geométrica en rojo coral sobre fondo negro carbón (`ic_launcher_foreground.xml`).
- Paleta: #101114 · #1D1E23 · #E5484D · #F4F4F5.

## 4. Desarrollo (resumen del procedimiento)
1. Configuración de Gradle y dependencias (Compose, Room, Retrofit, Gson, OkHttp, Coil).
2. Modelo de datos con Room: usuarios, trabajos, solicitudes y estados.
3. Cliente Retrofit de Nominatim con `User-Agent` propio.
4. ViewModel con StateFlow y reglas del flujo (aprobar, asignar, finalizar, confirmar).
5. Interfaz: tema oscuro, tarjetas con foto, botones tipo pill, etiquetas de estado, barra inferior por rol.
6. Pruebas del flujo completo con los tres roles.

## 5. Historial de prompts
1. "Necesito que me ayudes con una actividad de la materia de desarrollo de aplicaciones de android" + instrucciones del Ejercicio A3.1.
2. Descripción de la idea: app para conseguir trabajo rápido / contratar ayuda urgente; nombre VANTA; estilo visual oscuro con tarjetas, imágenes y botones redondos; paleta de colores.
3. Documento con la propuesta de la app: 3 tipos de usuario, tipos de trabajos, API Nominatim, flujo y funciones básicas/extra.
4. Respuestas a las preguntas de configuración: Kotlin + Jetpack Compose, datos locales con Room, versión básica completa.
5. (Agrega aquí los prompts siguientes que uses.)

## 6. Problemas encontrados y soluciones
| Problema | Cómo se resolvió |
|---|---|
| (ejemplo) La API devolvía error 403 | Se agregó el encabezado `User-Agent` exigido por Nominatim |
| (completa con los problemas reales que tengas al compilar/ejecutar) | |

## 7. Resultados
- (Capturas de pantalla: login, explorar, detalle, publicar con búsqueda de ubicación, panel del coordinador, perfil.)
- La app consume la API de Nominatim y usa los datos (nombre, latitud, longitud) para ubicar cada trabajo.

## 8. GitHub
- Repositorio: ________  · Docente agregado como colaborador: ________
