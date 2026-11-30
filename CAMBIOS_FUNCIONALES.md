# Cambios funcionales de VANTA

## Publicación de turnos
- El catálogo de trabajos de demostración dejó de insertarse automáticamente. Los turnos visibles se crean desde el formulario del solicitante.
- El título es texto libre y se utiliza como nombre del trabajo; se retiró el selector de categorías del formulario.
- El formulario solicita descripción, pago, hora de inicio y fin, fecha o urgencia para hoy, número de trabajadores (1 a 50), hasta seis fotografías y ubicación.
- Las fotografías se seleccionan desde el dispositivo y se muestran en la tarjeta y en el detalle del trabajo.
- La ubicación puede buscarse con Nominatim o seleccionarse con la ubicación del teléfono.

## Exploración de turnos
- Se quitaron los filtros de categorías.
- Los filtros disponibles son todos los turnos y turnos para hoy, además de búsqueda por texto.

## Perfiles y reseñas
- El perfil permite agregar o cambiar una foto desde el dispositivo; el prototipo no incluye aún registro de cuentas, por lo que la foto se añade después de entrar con un perfil de demostración.
- Los trabajadores pueden calificar al solicitante cuando el trabajo está confirmado.
- Los solicitantes pueden calificar al trabajador al confirmar el trabajo.
- Los usuarios pueden enviar una reseña a VANTA desde su perfil.
- El perfil del coordinador muestra la identidad de VANTA y una lista de clientes solicitantes ordenada por trabajos completados.
- El correo mostrado en el perfil corporativo es un dato de demostración y debe sustituirse por el correo real de la organización antes de publicar la app.

## Seguimiento y privacidad
- El coordinador puede asignar varios trabajadores hasta cubrir la cantidad solicitada. Cada trabajador marca su propia parte como terminada; el turno pasa a revisión del solicitante cuando todo el equipo ha terminado.
- Cuando una solicitud está aceptada y el trabajo asignado, el trabajador puede compartir voluntariamente su ubicación actual.
- El solicitante puede abrir en una aplicación de mapas la última ubicación compartida.
- Esto es una ubicación puntual compartida por el trabajador; no es rastreo GPS continuo ni funciona en segundo plano.

## Base de datos
- Room se actualizó a la versión 4 con migraciones 1→2→3→4 para conservar las cuentas y los datos existentes y agregar fotos, reseñas, fecha, cantidad de trabajadores y ubicación compartida.
- La migración elimina únicamente las publicaciones de demostración conocidas que venían precargadas en la versión anterior.

## Limitaciones actuales
- El proyecto sigue usando perfiles de demostración para entrar; todavía no existe un flujo de registro real con correo y contraseña.
- La foto de perfil se puede agregar desde el perfil después de iniciar sesión, no durante un registro.
- El correo corporativo es de demostración.
- El seguimiento de ubicación es voluntario y puntual, no en tiempo real.
