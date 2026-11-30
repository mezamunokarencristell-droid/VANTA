package com.vanta.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.vanta.app.data.Role
import com.vanta.app.data.UserEntity

private data class Tab(val key: String, val label: String, val icon: ImageVector)

private fun tabsFor(role: String): List<Tab> = when (role) {
    Role.WORKER -> listOf(
        Tab("explore", "Explorar", Icons.Outlined.Search),
        Tab("applications", "Solicitudes", Icons.Outlined.Assignment),
        Tab("profile", "Perfil", Icons.Outlined.Person),
    )
    Role.REQUESTER -> listOf(
        Tab("myjobs", "Mis trabajos", Icons.Outlined.Work),
        Tab("publish", "Publicar", Icons.Outlined.AddCircleOutline),
        Tab("profile", "Perfil", Icons.Outlined.Person),
    )
    else -> listOf(
        Tab("moderate", "Publicaciones", Icons.Outlined.FactCheck),
        Tab("assign", "Solicitudes", Icons.Outlined.Checklist),
        Tab("tracking", "Seguimiento", Icons.Outlined.Home),
        Tab("profile", "Perfil", Icons.Outlined.Person),
    )
}

@Composable
fun VantaApp(vm: VantaViewModel) {
    val user by vm.currentUser.collectAsState()
    val u = user
    if (u == null) LoginScreen { vm.login(it) } else MainShell(vm, u)
}

@Composable
private fun MainShell(vm: VantaViewModel, user: UserEntity) {
    val tabs = tabsFor(user.role)
    var tab by rememberSaveable(user.id) { mutableIntStateOf(0) }
    var openJobId by rememberSaveable { mutableStateOf<Long?>(null) }
    BackHandler(enabled = openJobId != null) { openJobId = null }

    Scaffold(
        containerColor = Carbon,
        bottomBar = {
            if (openJobId == null) {
                NavigationBar(containerColor = Graphite) {
                    tabs.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White, selectedTextColor = Coral,
                                indicatorColor = Coral,
                                unselectedIconColor = Muted, unselectedTextColor = Muted,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            val id = openJobId
            if (id != null) {
                JobDetailScreen(vm, user, id) { openJobId = null }
            } else {
                val open: (Long) -> Unit = { openJobId = it }
                when (tabs[tab].key) {
                    "explore" -> ExploreScreen(vm, open)
                    "applications" -> MyApplicationsScreen(vm, user, open)
                    "myjobs" -> MyJobsScreen(vm, user, open)
                    "publish" -> PublishScreen(vm, user)
                    "moderate" -> ModerateScreen(vm, open)
                    "assign" -> AssignScreen(vm, open)
                    "tracking" -> TrackingScreen(vm, open)
                    else -> ProfileScreen(vm, user) { vm.logout() }
                }
            }
        }
    }
}
