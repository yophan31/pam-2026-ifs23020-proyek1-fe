package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ToolsHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.ErrorUI
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.StatusChip
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventActionUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventDetailUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventViewModel

@Composable
fun SportEventDetailScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    sportEventViewModel: SportEventViewModel,
    sportEventId: String,
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiState by sportEventViewModel.uiStateFlow.collectAsState()

    var authToken by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiStateAuth.auth) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
            sportEventViewModel.getSportEventById(authToken, sportEventId)
        } else if (uiStateAuth.auth is AuthUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, removeBackStack = true)
        }
    }

    LaunchedEffect(uiState.sportEventDelete) {
        if (uiState.sportEventDelete is SportEventActionUIState.Success) {
            sportEventViewModel.resetActionStates()
            RouteHelper.to(navController, ConstHelper.RouteNames.SportEvents.path, removeBackStack = false)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Event") },
            text = { Text("Apakah Anda yakin ingin menghapus event ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        sportEventViewModel.deleteSportEvent(authToken, sportEventId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBarComponent(
                navController = navController,
                title = "Detail Event",
                showBackButton = true,
                customMenuItems = listOf(
                    org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.TopAppBarMenuItem(
                        text = "Edit",
                        icon = Icons.Default.Edit,
                        onClick = {
                            navController.navigate("sport-events/${sportEventId}/edit")
                        }
                    ),
                    org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.TopAppBarMenuItem(
                        text = "Hapus",
                        icon = Icons.Default.Delete,
                        onClick = { showDeleteDialog = true }
                    )
                )
            )
        }
    ) { padding ->
        when (val detailState = uiState.sportEventDetail) {
            is SportEventDetailUIState.Loading -> LoadingUI()
            is SportEventDetailUIState.Error -> ErrorUI(
                message = detailState.message,
                onRetry = { sportEventViewModel.getSportEventById(authToken, sportEventId) }
            )
            is SportEventDetailUIState.Success -> {
                val event = detailState.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Cover Image
                    AsyncImage(
                        model = ToolsHelper.getSportEventImage(event.id, System.currentTimeMillis().toString()),
                        contentDescription = "Cover ${event.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )

                    Column(modifier = Modifier.padding(16.dp)) {
                        // Title + Status
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusChip(status = event.status)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Info Cards
                        DetailInfoCard(
                            icon = Icons.Default.SportsSoccer,
                            label = "Kategori",
                            value = event.kategori
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailInfoCard(
                            icon = Icons.Default.CalendarToday,
                            label = "Tanggal Pelaksanaan",
                            value = event.tanggalEvent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailInfoCard(
                            icon = Icons.Default.LocationOn,
                            label = "Lokasi",
                            value = event.lokasi
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailInfoCard(
                            icon = Icons.Default.Groups,
                            label = "Penyelenggara",
                            value = event.penyelenggara
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Description
                        Text(
                            text = "Deskripsi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Edit Button
                        Button(
                            onClick = { navController.navigate("sport-events/${sportEventId}/edit") },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Event", fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = ButtonDefaults.outlinedButtonBorder
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hapus Event", fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
