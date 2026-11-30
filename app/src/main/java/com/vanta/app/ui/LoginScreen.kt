package com.vanta.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.app.data.Seed

@Composable
fun LoginScreen(onLogin: (Long) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Carbon)
            .statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VantaLogo(44.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("VANTA", color = Snow, fontWeight = FontWeight.Black, letterSpacing = 3.sp, fontSize = 20.sp)
            }
        }
        Spacer(Modifier.height(48.dp))
        Spacer(Modifier.height(12.dp))
        Text("ENTRAR COMO", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(12.dp))
        RoleCard(Icons.Outlined.Search, "Trabajador", "Busca trabajos y genera ingresos hoy") {
            onLogin(Seed.WORKER_ID)
        }
        Spacer(Modifier.height(12.dp))
        RoleCard(Icons.Outlined.Storefront, "Solicitante", "Publica una tarea urgente y encuentra ayuda") {
            onLogin(Seed.REQUESTER_ID)
        }
        Spacer(Modifier.height(12.dp))
        RoleCard(Icons.Outlined.AssignmentInd, "Coordinador", "Aprueba trabajos y asigna trabajadores") {
            onLogin(Seed.COORDINATOR_ID)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Prototipo escolar · usuarios y trabajos de demostración (ficticios).",
            color = Muted, fontSize = 11.sp,
        )
    }
}

@Composable
private fun RoleCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Graphite)
            .clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(Coral.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Coral) }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Snow, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 13.sp)
        }
        Text("→", color = Coral, fontSize = 20.sp)
    }
}
