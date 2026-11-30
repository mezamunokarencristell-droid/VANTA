package com.vanta.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.Handler
import android.widget.Toast
import android.app.DatePickerDialog
import android.net.Uri
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import com.vanta.app.data.Categories
import com.vanta.app.data.PlaceDto
import com.vanta.app.data.Status
import com.vanta.app.data.UserEntity
import java.util.Locale

private val ListPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp)

@Composable
private fun vantaChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = Graphite, labelColor = Snow,
    selectedContainerColor = Coral, selectedLabelColor = Color.White,
)

// ======================= TRABAJADOR =======================

@Composable
fun ExploreScreen(vm: VantaViewModel, onOpen: (Long) -> Unit) {
    val jobs by vm.jobs.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var onlyToday by rememberSaveable { mutableStateOf(false) }

    val list = jobs.filter {
        it.status == Status.APROBADO && (!onlyToday || it.urgent) &&
            (query.isBlank() || it.title.contains(query, true) ||
                it.description.contains(query, true) || it.placeName.contains(query, true))
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = ListPadding, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader("Turnos disponibles", "Encuentra oportunidades por turno o para hoy.")
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                placeholder = { Text("Buscar por título, descripción o zona") },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Muted) },
                shape = CircleShape, colors = vantaFieldColors(), modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = !onlyToday, onClick = { onlyToday = false },
                        label = { Text("Todos los turnos") }, shape = CircleShape, colors = vantaChipColors(),
                    )
                }
                item {
                    FilterChip(
                        selected = onlyToday, onClick = { onlyToday = true },
                        label = { Text("Para hoy") }, shape = CircleShape, colors = vantaChipColors(),
                    )
                }
            }
        }
        if (list.isEmpty()) item { EmptyState("Todavía no hay turnos publicados que coincidan con tu búsqueda.") }
        items(list, key = { it.id }) { job -> JobCard(job, onClick = { onOpen(job.id) }) }
    }
}

@Composable
private fun ShareWorkerLocationButton(vm: VantaViewModel, jobId: Long) {
    val ctx = LocalContext.current
    fun requestLocation() {
        val manager = ctx.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
        val provider = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { manager.isProviderEnabled(it) }
        if (provider == null) {
            Toast.makeText(ctx, "Activa la ubicación del teléfono", Toast.LENGTH_LONG).show()
            return
        }
        try {
            manager.requestSingleUpdate(provider, object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    vm.shareWorkerLocation(jobId, location.latitude, location.longitude)
                    Toast.makeText(ctx, "Ubicación compartida con el solicitante", Toast.LENGTH_LONG).show()
                }
                @Deprecated("Deprecated in Android") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }, Looper.getMainLooper())
            Toast.makeText(ctx, "Obteniendo ubicación para compartir…", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(ctx, "No se concedió permiso de ubicación", Toast.LENGTH_LONG).show()
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) requestLocation()
    }
    PillButton("Compartir mi ubicación actual", {
        val fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) requestLocation() else launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }, Modifier.fillMaxWidth(), outlined = true)
}

@Composable
fun MyApplicationsScreen(vm: VantaViewModel, user: UserEntity, onOpen: (Long) -> Unit) {
    val jobs by vm.jobs.collectAsState()
    val apps by vm.applications.collectAsState()
    val mine = apps.filter { it.workerId == user.id }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = ListPadding, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("Mis solicitudes", "Historial y asignaciones activas.") }
        if (mine.isEmpty()) item { EmptyState("Aún no has solicitado ningún trabajo.") }
        items(mine, key = { it.id }) { app ->
            val job = jobs.firstOrNull { it.id == app.jobId }
            if (job != null) {
                JobCard(job, onClick = { onOpen(job.id) }) {
                    Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mi solicitud: ", color = Muted, fontSize = 13.sp)
                            StatusChip(app.status)
                        }
                        when {
                            app.status == Status.APROBADA && job.status == Status.ASIGNADO -> {
                                ShareWorkerLocationButton(vm, job.id)
                                PillButton("Marcar como terminado", { vm.markFinished(job.id, user.id) }, Modifier.fillMaxWidth())
                            }
                            app.status == Status.TRABAJADOR_TERMINO && job.status != Status.COMPLETADO ->
                                Text("Tu parte está terminada; el equipo está finalizando el turno.", color = Coral, fontSize = 13.sp)
                            job.status == Status.FINALIZADO ->
                                Text("Esperando confirmación del solicitante…", color = Muted, fontSize = 13.sp)
                            job.status == Status.COMPLETADO && app.status == Status.APROBADA ->
                                Text("Trabajo confirmado ✓", color = statusColor(Status.COMPLETADO), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ======================= SOLICITANTE =======================

@Composable
fun MyJobsScreen(vm: VantaViewModel, user: UserEntity, onOpen: (Long) -> Unit) {
    val ctx = LocalContext.current
    val jobs by vm.jobs.collectAsState()
    val mine = jobs.filter { it.requesterId == user.id }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = ListPadding, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("Mis trabajos", "Lo que has publicado y su estado.") }
        if (mine.isEmpty()) item { EmptyState("Todavía no has publicado trabajos.") }
        items(mine, key = { it.id }) { job ->
            JobCard(job, onClick = { onOpen(job.id) }) {
                when (job.status) {
                    Status.PENDIENTE -> Text(
                        "En revisión del coordinador…", color = Muted, fontSize = 13.sp,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    )
                    Status.FINALIZADO -> PillButton(
                        "Confirmar trabajo completado", { vm.confirmCompleted(job.id) },
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    )
                }
                if (job.workerLat != null && job.workerLon != null) {
                    Text("Última ubicación compartida del trabajador", color = Coral, fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    PillButton("Ver ubicación en mapa", {
                        val mapUri = Uri.parse("geo:${job.workerLat},${job.workerLon}?q=${job.workerLat},${job.workerLon}(Trabajador)")
                        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, mapUri)) } catch (_: Exception) {
                            Toast.makeText(ctx, "No hay una aplicación de mapas disponible", Toast.LENGTH_SHORT).show()
                        }
                    }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), outlined = true)
                }
            }
        }
    }
}

@Composable
fun PublishScreen(vm: VantaViewModel, user: UserEntity) {
    val ctx = LocalContext.current
    val search by vm.search.collectAsState()
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var pay by rememberSaveable { mutableStateOf("") }
    var start by rememberSaveable { mutableStateOf("09:00") }
    var end by rememberSaveable { mutableStateOf("13:00") }
    var urgent by rememberSaveable { mutableStateOf(true) }
    var jobDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var workersNeeded by rememberSaveable { mutableStateOf("1") }
    var placeQuery by rememberSaveable { mutableStateOf("") }
    var place by remember { mutableStateOf<PlaceDto?>(null) }
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { selected ->
        selected.forEach { uri ->
            try { ctx.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
        }
        photos = (photos + selected).distinct().take(6)
    }

    fun readCurrentLocation() {
        val locationManager = ctx.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
        val provider = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { locationManager.isProviderEnabled(it) }
        if (provider == null) {
            Toast.makeText(ctx, "Activa la ubicación/GPS e inténtalo de nuevo", Toast.LENGTH_LONG).show()
            return
        }
        try {
            locationManager.requestSingleUpdate(provider, object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    Thread {
                        val coordinatesName = "Mi ubicación (${String.format(Locale.US, "%.5f", location.latitude)}, ${String.format(Locale.US, "%.5f", location.longitude)})"
                        val addressName = try {
                            @Suppress("DEPRECATION")
                            Geocoder(ctx, Locale("es", "MX")).getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()?.getAddressLine(0)
                        } catch (_: Exception) { null }
                        val display = addressName?.takeIf { it.isNotBlank() } ?: coordinatesName
                        Handler(Looper.getMainLooper()).post {
                            place = PlaceDto(display, location.latitude.toString(), location.longitude.toString())
                            placeQuery = display
                            Toast.makeText(ctx, "Ubicación actual seleccionada", Toast.LENGTH_SHORT).show()
                        }
                    }.start()
                }
                @Deprecated("Deprecated in Android") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }, Looper.getMainLooper())
            Toast.makeText(ctx, "Obteniendo ubicación…", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(ctx, "No se concedió permiso de ubicación", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(ctx, "No se pudo obtener la ubicación: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) readCurrentLocation()
        else Toast.makeText(ctx, "Permite el acceso a la ubicación para usar esta función", Toast.LENGTH_LONG).show()
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(ListPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader("Publicar trabajo", "Describe el turno y envíalo al equipo VANTA para revisión.")
        OutlinedTextField(title, { title = it }, label = { Text("Título del trabajo o tipo de actividad") }, singleLine = true,
            shape = RoundedCornerShape(20.dp), colors = vantaFieldColors(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(description, { description = it }, label = { Text("Descripción del trabajo") },
            shape = RoundedCornerShape(20.dp), colors = vantaFieldColors(), modifier = Modifier.fillMaxWidth(), minLines = 3)
        OutlinedTextField(pay, { pay = it.filter(Char::isDigit) }, label = { Text("Pago ofrecido (MXN)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(20.dp),
            colors = vantaFieldColors(), modifier = Modifier.fillMaxWidth())

        Text("HORARIO DEL TURNO", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(start, { start = it }, label = { Text("Inicio HH:mm") }, singleLine = true,
                shape = RoundedCornerShape(20.dp), colors = vantaFieldColors(), modifier = Modifier.weight(1f))
            OutlinedTextField(end, { end = it }, label = { Text("Fin HH:mm") }, singleLine = true,
                shape = RoundedCornerShape(20.dp), colors = vantaFieldColors(), modifier = Modifier.weight(1f))
        }
        OutlinedTextField(workersNeeded, { workersNeeded = it.filter(Char::isDigit).take(2) },
            label = { Text("¿Cuántos trabajadores necesitas?") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(20.dp),
            colors = vantaFieldColors(), modifier = Modifier.fillMaxWidth())

        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Graphite).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Trabajo para hoy", color = Snow, fontWeight = FontWeight.SemiBold)
                Text("Se marcará como urgente", color = Muted, fontSize = 12.sp)
            }
            Switch(checked = urgent, onCheckedChange = { urgent = it; if (it) jobDate = LocalDate.now().toString() },
                colors = SwitchDefaults.colors(checkedTrackColor = Coral, checkedThumbColor = Color.White))
        }
        if (!urgent) {
            val date = try { LocalDate.parse(jobDate) } catch (_: Exception) { LocalDate.now().plusDays(1) }
            OutlinedButton(onClick = {
                val cal = Calendar.getInstance()
                DatePickerDialog(ctx, { _, y, m, d -> jobDate = LocalDate.of(y, m + 1, d).toString() },
                    date.year, date.monthValue - 1, date.dayOfMonth).apply { datePicker.minDate = System.currentTimeMillis() }.show()
            }, modifier = Modifier.fillMaxWidth()) { Text("Fecha del trabajo: $jobDate", color = Snow) }
        } else {
            Text("Fecha asignada: Hoy", color = Coral, fontWeight = FontWeight.SemiBold)
        }

        Text("FOTOGRAFÍAS DEL TRABAJO (máximo 6)", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        PillButton("Agregar fotos", { photoPicker.launch(arrayOf("image/*")) }, Modifier.fillMaxWidth(), outlined = true)
        if (photos.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(photos) { uri ->
                    Box {
                        AsyncImage(model = uri, contentDescription = "Foto del trabajo", contentScale = ContentScale.Crop,
                            modifier = Modifier.size(104.dp).clip(RoundedCornerShape(14.dp)))
                        Text("×", color = Color.White, modifier = Modifier.align(Alignment.TopEnd).clip(CircleShape)
                            .background(Coral).clickable { photos = photos - uri }.padding(horizontal = 7.dp, vertical = 2.dp))
                    }
                }
            }
        }

        Text("UBICACIÓN", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        OutlinedTextField(placeQuery, { placeQuery = it; place = null }, label = { Text("Escribe la dirección o zona") }, singleLine = true,
            shape = RoundedCornerShape(20.dp), colors = vantaFieldColors(), modifier = Modifier.fillMaxWidth())
        PillButton("Usar mi ubicación actual", {
            val fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (fine || coarse) readCurrentLocation() else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }, Modifier.fillMaxWidth(), outlined = true)
        PillButton(if (search.loading) "Buscando…" else "Buscar dirección", { vm.searchPlace(placeQuery) },
            Modifier.fillMaxWidth(), enabled = !search.loading, outlined = true)
        search.error?.let { Text(it, color = Coral, fontSize = 13.sp) }
        search.results.forEach { r ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Graphite).clickable { place = r; vm.clearSearch() }.padding(14.dp)) {
                Text(r.displayName, color = Snow, fontSize = 13.sp)
                Text("lat ${r.lat} · lon ${r.lon}", color = Muted, fontSize = 11.sp)
            }
        }
        place?.let { Text("Ubicación seleccionada: ${it.displayName}", color = Coral, fontSize = 13.sp) }
        PillButton("Enviar al coordinador", {
            val payInt = pay.toIntOrNull()
            val count = workersNeeded.toIntOrNull()
            val p = place
            when {
                title.isBlank() -> Toast.makeText(ctx, "Escribe el título del trabajo", Toast.LENGTH_SHORT).show()
                description.isBlank() -> Toast.makeText(ctx, "Agrega una descripción", Toast.LENGTH_SHORT).show()
                payInt == null || payInt <= 0 -> Toast.makeText(ctx, "Indica un pago válido", Toast.LENGTH_SHORT).show()
                start.isBlank() || end.isBlank() -> Toast.makeText(ctx, "Indica el horario", Toast.LENGTH_SHORT).show()
                count == null || count !in 1..50 -> Toast.makeText(ctx, "Indica entre 1 y 50 trabajadores", Toast.LENGTH_SHORT).show()
                p == null -> Toast.makeText(ctx, "Busca y selecciona una ubicación", Toast.LENGTH_SHORT).show()
                else -> {
                    vm.publishJob(user.id, title, description, payInt, start, end, urgent, jobDate, count, p, photos.map { it.toString() })
                    Toast.makeText(ctx, "Trabajo enviado al coordinador", Toast.LENGTH_LONG).show()
                    title = ""; description = ""; pay = ""; placeQuery = ""; place = null; photos = emptyList()
                }
            }
        }, Modifier.fillMaxWidth())
        Text("Las fotografías y la ubicación se adjuntan a la publicación para que el trabajador conozca los detalles del turno.", color = Muted, fontSize = 11.sp)
    }
}

// ======================= COORDINADOR =======================

@Composable
fun ModerateScreen(vm: VantaViewModel, onOpen: (Long) -> Unit) {
    val jobs by vm.jobs.collectAsState()
    val pending = jobs.filter { it.status == Status.PENDIENTE }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = ListPadding, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("Publicaciones", "Revisa y aprueba los trabajos nuevos.") }
        if (pending.isEmpty()) item { EmptyState("No hay publicaciones pendientes.") }
        items(pending, key = { it.id }) { job ->
            JobCard(job, onClick = { onOpen(job.id) }) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PillButton("Rechazar", { vm.rejectJob(job.id) }, Modifier.weight(1f), outlined = true)
                    PillButton("Aprobar", { vm.approveJob(job.id) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun AssignScreen(vm: VantaViewModel, onOpen: (Long) -> Unit) {
    val jobs by vm.jobs.collectAsState()
    val apps by vm.applications.collectAsState()
    val users by vm.users.collectAsState()
    val open = apps.filter { a ->
        a.status == Status.PENDIENTE && jobs.any { it.id == a.jobId && it.status == Status.APROBADO }
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = ListPadding, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("Solicitudes", "Elige a quién asignar cada trabajo.") }
        if (open.isEmpty()) item { EmptyState("No hay solicitudes por revisar.") }
        items(open, key = { it.id }) { app ->
            val job = jobs.first { it.id == app.jobId }
            val worker = users.firstOrNull { it.id == app.workerId }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Graphite)
                    .clickable { onOpen(job.id) }.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(job.title, color = Snow, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("\$${job.pay} MXN · ${job.startTime}–${job.endTime}", color = Muted, fontSize = 13.sp)
                Text(
                    "Candidato: ${worker?.name ?: "—"}  ★ ${worker?.rating ?: "-"}  ·  ${worker?.completedJobs ?: 0} trabajos",
                    color = Snow, fontSize = 13.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton("Rechazar", { vm.rejectApplication(app) }, Modifier.weight(1f), outlined = true)
                    PillButton("Asignar", { vm.assign(app) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun TrackingScreen(vm: VantaViewModel, onOpen: (Long) -> Unit) {
    val jobs by vm.jobs.collectAsState()
    val tracked = jobs.filter { it.status != Status.PENDIENTE && it.status != Status.APROBADO }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = ListPadding, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("Seguimiento", "Tareas activas e historial.") }
        if (tracked.isEmpty()) item { EmptyState("Aún no hay tareas asignadas.") }
        items(tracked, key = { it.id }) { job -> JobCard(job, onClick = { onOpen(job.id) }) }
    }
}

// ======================= PERFIL =======================

@Composable
fun ProfileScreen(vm: VantaViewModel, user: UserEntity, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    val reviews by vm.reviewsFor(user.id).collectAsState(initial = emptyList())
    val companyReviews by vm.reviewsFor(com.vanta.app.data.Seed.COORDINATOR_ID).collectAsState(initial = emptyList())
    val allUsers by vm.users.collectAsState()
    var companyRating by rememberSaveable { mutableStateOf(5) }
    var companyComment by rememberSaveable { mutableStateOf("") }
    var companyReviewSent by rememberSaveable { mutableStateOf(false) }
    val profilePhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { ctx.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
            vm.updateProfilePhoto(user.id, uri.toString())
        }
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Box(Modifier.size(96.dp).clip(CircleShape).background(Coral), contentAlignment = Alignment.Center) {
            if (user.photoUri.isNotBlank()) AsyncImage(model = user.photoUri, contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Text(if (user.role == com.vanta.app.data.Role.COORDINATOR) "V" else user.name.first().toString(),
                color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
        }
        PillButton("Agregar o cambiar foto de perfil", { profilePhotoPicker.launch(arrayOf("image/*")) }, Modifier.fillMaxWidth(), outlined = true)
        Text(if (user.role == com.vanta.app.data.Role.COORDINATOR) "VANTA · Servicios y oportunidades" else user.name,
            color = Snow, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        StatusChip(if (user.role == com.vanta.app.data.Role.COORDINATOR) "EMPRESA / ADMINISTRACIÓN" else user.role)
        if (user.role == com.vanta.app.data.Role.COORDINATOR) {
            Text("Plataforma de conexión entre solicitantes y trabajadores por turno.", color = Muted, fontSize = 13.sp)
            Text("Correo de contacto: contacto@vanta.app (demostración)", color = Snow, fontSize = 13.sp)
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Graphite).padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly) {
            Stat("★ ${user.rating}", if (user.role == com.vanta.app.data.Role.COORDINATOR) "Calificación empresa" else "Calificación")
            Stat("${user.completedJobs}", if (user.role == com.vanta.app.data.Role.COORDINATOR) "Clientes / trabajos" else "Trabajos realizados")
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Graphite).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (user.role == com.vanta.app.data.Role.COORDINATOR) "RESEÑAS DE VANTA" else "RESEÑAS", color = Coral,
                fontWeight = FontWeight.Bold, fontSize = 12.sp)
            if (reviews.isEmpty()) Text("Todavía no hay reseñas registradas.", color = Muted, fontSize = 13.sp)
            reviews.forEach { review ->
                Text("★ ${review.rating}/5", color = Coral, fontWeight = FontWeight.Bold)
                if (review.comment.isNotBlank()) Text(review.comment, color = Snow, fontSize = 13.sp)
            }
        }
        if (user.role == com.vanta.app.data.Role.COORDINATOR) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Graphite).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CLIENTES FRECUENTES", color = Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                val frequent = allUsers.filter { it.role == com.vanta.app.data.Role.REQUESTER }.sortedByDescending { it.completedJobs }
                if (frequent.isEmpty()) Text("Aún no hay clientes frecuentes.", color = Muted, fontSize = 13.sp)
                frequent.forEach { client -> Text("${client.name} · ${client.completedJobs} trabajos · ★ ${client.rating}", color = Snow, fontSize = 13.sp) }
            }
        } else {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Graphite).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CALIFICA A VANTA", color = Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (companyReviewSent) Text("Gracias por compartir tu opinión.", color = Snow, fontSize = 13.sp)
                else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { value -> androidx.compose.material3.FilterChip(
                            selected = companyRating == value, onClick = { companyRating = value }, label = { Text("★ $value") }) }
                    }
                    OutlinedTextField(companyComment, { companyComment = it }, label = { Text("Reseña de la empresa (opcional)") },
                        modifier = Modifier.fillMaxWidth(), minLines = 2)
                    PillButton("Enviar reseña a VANTA", {
                        vm.addReview(com.vanta.app.data.Seed.COORDINATOR_ID, user.id, companyRating, companyComment)
                        companyReviewSent = true
                    }, Modifier.fillMaxWidth())
                }
            }
            if (companyReviews.isNotEmpty()) {
                Text("Opiniones sobre VANTA", color = Coral, fontWeight = FontWeight.Bold)
                companyReviews.forEach { Text("★ ${it.rating}/5  ${it.comment}", color = Snow, fontSize = 12.sp) }
            }
        }
        Text("Mapas y búsqueda de ubicaciones: © colaboradores de OpenStreetMap", color = Muted, fontSize = 10.sp)
        PillButton("Cerrar sesión", onLogout, Modifier.fillMaxWidth(), outlined = true)
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Coral, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}
