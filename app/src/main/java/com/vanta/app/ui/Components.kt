@file:OptIn(ExperimentalMaterial3Api::class)

package com.vanta.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vanta.app.data.JobEntity
import com.vanta.app.data.Status

fun categoryIcon(label: String): ImageVector = when (label) {
    "Turnos" -> Icons.Outlined.Coffee
    "Mudanzas" -> Icons.Outlined.LocalShipping
    "Mascotas" -> Icons.Outlined.Pets
    "Eventos" -> Icons.Outlined.Celebration
    "Tutorías" -> Icons.Outlined.School
    "Negocios" -> Icons.Outlined.Store
    else -> Icons.Outlined.Work
}

fun statusColor(status: String): Color = when (status) {
    "URGENTE", Status.RECHAZADO, Status.RECHAZADA -> Coral
    Status.PENDIENTE -> Color(0xFFFFB020)
    Status.APROBADO, Status.APROBADA, Status.COMPLETADO -> Color(0xFF3DDC97)
    Status.ASIGNADO -> Color(0xFF5AA9FF)
    Status.FINALIZADO -> Color(0xFFB794F6)
    else -> Muted
}

fun durationLabel(job: JobEntity): String {
    val day = if (job.urgent) "Hoy" else job.jobDate.ifBlank { "Programado" }
    val hours = try {
        val (a, b) = listOf(job.startTime, job.endTime).map {
            val p = it.trim().split(":")
            p[0].toInt() * 60 + p[1].toInt()
        }
        (b - a) / 60.0
    } catch (e: Exception) {
        0.0
    }
    if (hours <= 0.0) return day
    val text = if (hours % 1.0 == 0.0) "${hours.toInt()} h" else String.format("%.1f h", hours)
    return "$day · $text"
}

@Composable
fun VantaLogo(size: Dp = 36.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size / 3.5f)).background(Coral),
        contentAlignment = Alignment.Center,
    ) {
        Text("V", color = Color.White, fontWeight = FontWeight.Black, fontSize = (size.value * 0.55f).sp)
    }
}

@Composable
fun StatusChip(text: String, modifier: Modifier = Modifier) {
    val color = statusColor(text)
    Box(
        modifier
            .clip(CircleShape)
            .background(Carbon.copy(alpha = 0.8f))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
) {
    if (outlined) {
        OutlinedButton(
            onClick = onClick, enabled = enabled, shape = CircleShape,
            border = BorderStroke(1.dp, Outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Snow),
            modifier = modifier.height(48.dp),
        ) { Text(text, fontWeight = FontWeight.SemiBold) }
    } else {
        Button(
            onClick = onClick, enabled = enabled, shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Coral, contentColor = Color.White,
                disabledContainerColor = Graphite, disabledContentColor = Muted,
            ),
            modifier = modifier.height(48.dp),
        ) { Text(text, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.padding(top = 8.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VantaLogo(30.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("VANTA", color = Snow, fontWeight = FontWeight.Black, letterSpacing = 2.sp, fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(title, color = Snow, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 14.sp)
    }
}

@Composable
fun EmptyState(text: String) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Graphite).padding(32.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = Muted) }
}

@Composable
fun JobCard(
    job: JobEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Graphite),
    ) {
        Box(Modifier.fillMaxWidth().height(170.dp)) {
            // Fondo de respaldo mientras carga la foto (o si no hay internet)
            Box(
                Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Graphite, Color(0xFF2A1C1E)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(categoryIcon(job.category), null, tint = Coral.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
            }
            AsyncImage(
                model = job.photoUris.lineSequence().firstOrNull()?.takeIf { it.isNotBlank() } ?: job.imageUrl,
                contentDescription = job.title,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Carbon.copy(alpha = 0.9f))))
            )
            Row(
                Modifier.align(Alignment.TopStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (job.urgent) StatusChip("URGENTE")
                StatusChip(job.status)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(job.title, color = Snow, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Turno · ${durationLabel(job)}", color = Snow.copy(alpha = 0.75f), fontSize = 13.sp)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("\$${job.pay} MXN", color = Coral, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, tint = Muted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        job.placeName, color = Muted, fontSize = 12.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${job.startTime}–${job.endTime}", color = Snow, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("${job.workersNeeded} trabajador(es)", color = Muted, fontSize = 11.sp)
            }
        }
        footer?.invoke(this)
    }
}
