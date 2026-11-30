package com.vanta.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vanta.app.data.Role
import com.vanta.app.data.Status
import com.vanta.app.data.UserEntity

@Composable
fun JobDetailScreen(vm: VantaViewModel, user: UserEntity, jobId: Long, onBack: () -> Unit) {
    val jobs by vm.jobs.collectAsState()
    val apps by vm.applications.collectAsState()
    val users by vm.users.collectAsState()
    val ctx = LocalContext.current
    var reviewRating by remember(jobId) { mutableStateOf(5) }
    var reviewComment by remember(jobId) { mutableStateOf("") }
    var reviewSent by remember(jobId) { mutableStateOf(false) }

    val job = jobs.firstOrNull { it.id == jobId }
    if (job == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp)) {
            EmptyState("Trabajo no encontrado.")
            Spacer(Modifier.height(16.dp))
            PillButton("Volver", onBack)
        }
        return
    }
    val requester = users.firstOrNull { it.id == job.requesterId }
    val assignedWorker = users.firstOrNull { it.id == job.assignedWorkerId }
    val jobApps = apps.filter { it.jobId == job.id }
    val assignedWorkers = jobApps.filter { it.status == Status.APROBADA || it.status == Status.TRABAJADOR_TERMINO }
        .mapNotNull { application -> users.firstOrNull { it.id == application.workerId } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(280.dp)) {
            Box(
                Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Graphite, Color(0xFF2A1C1E)))),
                contentAlignment = Alignment.Center,
            ) { Icon(categoryIcon(job.category), null, tint = Coral.copy(alpha = 0.5f), modifier = Modifier.size(64.dp)) }
            AsyncImage(
                model = job.photoUris.lineSequence().firstOrNull()?.takeIf { it.isNotBlank() } ?: job.imageUrl,
                contentDescription = job.title,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Carbon.copy(alpha = 0.5f), Color.Transparent, Carbon))))
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(12.dp).clip(CircleShape).background(Carbon.copy(alpha = 0.7f)),
            ) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = Snow) }
        }

        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (job.urgent) StatusChip("URGENTE")
                StatusChip(job.status)
            }
            Text(job.title, color = Snow, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("Turno · ${durationLabel(job)} · ${job.workersNeeded} trabajador(es)", color = Muted)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoTile("Pago ofrecido", "\$${job.pay} MXN", Modifier.weight(1f), highlight = true)
                InfoTile("Horario", "${job.startTime}–${job.endTime}", Modifier.weight(1f))
            }

            Text(job.description, color = Snow, fontSize = 15.sp, lineHeight = 22.sp)

            val attachedPhotos = job.photoUris.lineSequence().filter { it.isNotBlank() }.toList()
            if (attachedPhotos.isNotEmpty()) {
                Text("FOTOGRAFÍAS DEL TRABAJO", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    items(attachedPhotos.size) { index ->
                        val photo = attachedPhotos[index]
                        coil.compose.AsyncImage(model = photo, contentDescription = "Fotografía del trabajo",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.size(180.dp, 130.dp).clip(RoundedCornerShape(16.dp)))
                    }
                }
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Graphite).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, tint = Coral, modifier = Modifier.size(18.dp))
                    Text("  Ubicación aproximada", color = Muted, fontSize = 12.sp)
                }
                Text(job.placeName, color = Snow, fontSize = 14.sp)
                if (job.lat != null && job.lon != null) {
                    PillButton("Ver en mapa", {
                        val uri = Uri.parse("geo:${job.lat},${job.lon}?q=${job.lat},${job.lon}(${Uri.encode(job.title)})")
                        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (e: Exception) { }
                    }, Modifier.fillMaxWidth(), outlined = true)
                }
            }

            Text("Publicado por ${requester?.name ?: "—"}", color = Muted, fontSize = 13.sp)
            if (assignedWorkers.isNotEmpty())
                Text("Equipo asignado: ${assignedWorkers.joinToString { it.name }}", color = statusColor(Status.ASIGNADO), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

            // ---- Acciones según el rol ----
            when (user.role) {
                Role.WORKER -> {
                    val mine = jobApps.firstOrNull { it.workerId == user.id }
                    if (mine != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mi solicitud: ", color = Muted, fontSize = 13.sp)
                            StatusChip(mine.status)
                        }
                        if (mine.status == Status.APROBADA && job.status == Status.ASIGNADO)
                            PillButton("Marcar como terminado", { vm.markFinished(job.id, user.id) }, Modifier.fillMaxWidth())
                        else if (mine.status == Status.APROBADA && job.status == Status.APROBADO)
                            Text("Has sido seleccionado; el coordinador está completando el equipo de trabajo.", color = Coral, fontSize = 13.sp)
                        else if (mine.status == Status.TRABAJADOR_TERMINO)
                            Text("Tu parte del turno está terminada.", color = Coral, fontSize = 13.sp)
                    } else if (job.status == Status.APROBADO) {
                        PillButton("Solicitar este trabajo", { vm.apply(job.id, user.id) }, Modifier.fillMaxWidth())
                    }
                }
                Role.REQUESTER -> {
                    if (job.status == Status.FINALIZADO) {
                        if (assignedWorker != null) {
                            Text("CALIFICA AL EQUIPO DE TRABAJO", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..5).forEach { value -> androidx.compose.material3.FilterChip(
                                    selected = reviewRating == value, onClick = { reviewRating = value }, label = { Text("★ $value") }) }
                            }
                            OutlinedTextField(reviewComment, { reviewComment = it }, label = { Text("Reseña del trabajador (opcional)") },
                                modifier = Modifier.fillMaxWidth(), minLines = 2)
                        }
                        PillButton("Confirmar y finalizar trabajo", {
                            assignedWorkers.forEach { worker -> vm.addReview(worker.id, user.id, reviewRating, reviewComment) }
                            vm.confirmCompleted(job.id)
                        }, Modifier.fillMaxWidth())
                    }
                }
                Role.COORDINATOR -> {
                    if (job.status == Status.PENDIENTE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PillButton("Rechazar", { vm.rejectJob(job.id) }, Modifier.weight(1f), outlined = true)
                            PillButton("Aprobar", { vm.approveJob(job.id) }, Modifier.weight(1f))
                        }
                    }
                    if (job.status == Status.APROBADO) {
                        Text("CANDIDATOS", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        val pending = jobApps.filter { it.status == Status.PENDIENTE }
                        if (pending.isEmpty()) Text("Aún no hay solicitudes.", color = Muted, fontSize = 13.sp)
                        pending.forEach { app ->
                            val w = users.firstOrNull { it.id == app.workerId }
                            Column(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Graphite).padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("${w?.name ?: "—"}  ★ ${w?.rating ?: "-"}  ·  ${w?.completedJobs ?: 0} trabajos", color = Snow, fontSize = 14.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PillButton("Rechazar", { vm.rejectApplication(app) }, Modifier.weight(1f), outlined = true)
                                    PillButton("Asignar", { vm.assign(app) }, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            if (user.role == Role.WORKER && job.status == Status.COMPLETADO && !reviewSent) {
                Text("CALIFICA AL SOLICITANTE", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { value ->
                        androidx.compose.material3.FilterChip(
                            selected = reviewRating == value,
                            onClick = { reviewRating = value },
                            label = { Text("★ $value") },
                        )
                    }
                }
                OutlinedTextField(
                    value = reviewComment, onValueChange = { reviewComment = it },
                    label = { Text("Escribe una reseña (opcional)") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2,
                )
                PillButton("Enviar calificación", {
                    vm.addReview(job.requesterId, user.id, reviewRating, reviewComment)
                    reviewSent = true
                }, Modifier.fillMaxWidth())
            } else if (reviewSent) {
                Text("Gracias por calificar al solicitante.", color = Coral, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier, highlight: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(Graphite).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = if (highlight) Coral else Snow, fontSize = 18.sp, fontWeight = FontWeight.Black)
    }
}
