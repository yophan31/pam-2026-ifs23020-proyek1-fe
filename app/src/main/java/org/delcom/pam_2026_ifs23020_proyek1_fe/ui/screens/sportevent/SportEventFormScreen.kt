package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.RequestSportEvent
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.SportEventKategori
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.SportEventStatus
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventActionUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventDetailUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventViewModel

// ─── ADD SCREEN ───────────────────────────────────────────────────────

@Composable
fun SportEventAddScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    sportEventViewModel: SportEventViewModel,
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiState by sportEventViewModel.uiStateFlow.collectAsState()
    var authToken by remember { mutableStateOf("") }

    LaunchedEffect(uiStateAuth.auth) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        } else if (uiStateAuth.auth is AuthUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, removeBackStack = true)
        }
    }

    LaunchedEffect(uiState.sportEventAdd) {
        if (uiState.sportEventAdd is SportEventActionUIState.Success) {
            sportEventViewModel.resetActionStates()
            RouteHelper.to(navController, ConstHelper.RouteNames.SportEvents.path, removeBackStack = false)
        }
    }

    Scaffold(
        topBar = {
            TopAppBarComponent(
                navController = navController,
                title = "Tambah Event Baru",
                showBackButton = true,
            )
        }
    ) { padding ->
        SportEventForm(
            modifier = Modifier.padding(padding),
            isLoading = uiState.sportEventAdd is SportEventActionUIState.Loading &&
                    uiState.sportEventAdd != SportEventActionUIState.Loading,
            errorMessage = if (uiState.sportEventAdd is SportEventActionUIState.Error)
                (uiState.sportEventAdd as SportEventActionUIState.Error).message else null,
            onSubmit = { request ->
                sportEventViewModel.postSportEvent(authToken, request)
            }
        )
    }
}

// ─── EDIT SCREEN ──────────────────────────────────────────────────────

@Composable
fun SportEventEditScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    sportEventViewModel: SportEventViewModel,
    sportEventId: String,
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiState by sportEventViewModel.uiStateFlow.collectAsState()
    var authToken by remember { mutableStateOf("") }

    LaunchedEffect(uiStateAuth.auth) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
            sportEventViewModel.getSportEventById(authToken, sportEventId)
        } else if (uiStateAuth.auth is AuthUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, removeBackStack = true)
        }
    }

    LaunchedEffect(uiState.sportEventEdit) {
        if (uiState.sportEventEdit is SportEventActionUIState.Success) {
            sportEventViewModel.resetActionStates()
            navController.navigate("sport-events/$sportEventId") {
                popUpTo("sport-events/$sportEventId/edit") { inclusive = true }
            }
        }
    }

    when (val detailState = uiState.sportEventDetail) {
        is SportEventDetailUIState.Loading -> LoadingUI()
        is SportEventDetailUIState.Error -> {
            Scaffold(
                topBar = {
                    TopAppBarComponent(navController = navController, title = "Edit Event", showBackButton = true)
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    Text("Gagal memuat data: ${detailState.message}")
                }
            }
        }
        is SportEventDetailUIState.Success -> {
            val event = detailState.data
            Scaffold(
                topBar = {
                    TopAppBarComponent(
                        navController = navController,
                        title = "Edit Event",
                        showBackButton = true,
                    )
                }
            ) { padding ->
                SportEventForm(
                    modifier = Modifier.padding(padding),
                    initialTitle = event.title,
                    initialDescription = event.description,
                    initialKategori = event.kategori,
                    initialTanggal = event.tanggalEvent,
                    initialLokasi = event.lokasi,
                    initialStatus = event.status,
                    initialPenyelenggara = event.penyelenggara,
                    isLoading = uiState.sportEventEdit is SportEventActionUIState.Loading &&
                            uiState.sportEventEdit != SportEventActionUIState.Loading,
                    errorMessage = if (uiState.sportEventEdit is SportEventActionUIState.Error)
                        (uiState.sportEventEdit as SportEventActionUIState.Error).message else null,
                    onSubmit = { request ->
                        sportEventViewModel.putSportEvent(authToken, sportEventId, request)
                    }
                )
            }
        }
    }
}

// ─── SHARED FORM ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportEventForm(
    modifier: Modifier = Modifier,
    initialTitle: String = "",
    initialDescription: String = "",
    initialKategori: String = "",
    initialTanggal: String = "",
    initialLokasi: String = "",
    initialStatus: String = "akan datang",
    initialPenyelenggara: String = "",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSubmit: (RequestSportEvent) -> Unit,
) {
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf(initialDescription) }
    var kategori by remember { mutableStateOf(initialKategori) }
    var tanggal by remember { mutableStateOf(initialTanggal) }
    var lokasi by remember { mutableStateOf(initialLokasi) }
    var status by remember { mutableStateOf(initialStatus) }
    var penyelenggara by remember { mutableStateOf(initialPenyelenggara) }

    var kategoriExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(isLoading) { if (!isLoading) isSubmitting = false }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Error messages
        val displayError = errorMessage ?: formError
        displayError?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; formError = null },
            label = { Text("Judul Event") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it; formError = null },
            label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            minLines = 3,
            maxLines = 6
        )

        // Kategori Dropdown
        ExposedDropdownMenuBox(
            expanded = kategoriExpanded,
            onExpandedChange = { kategoriExpanded = !kategoriExpanded }
        ) {
            OutlinedTextField(
                value = kategori,
                onValueChange = {},
                readOnly = true,
                label = { Text("Kategori Olahraga") },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
            )
            ExposedDropdownMenu(
                expanded = kategoriExpanded,
                onDismissRequest = { kategoriExpanded = false }
            ) {
                SportEventKategori.entries.forEach { k ->
                    DropdownMenuItem(
                        text = { Text(k.label) },
                        onClick = {
                            kategori = k.label
                            kategoriExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = tanggal,
            onValueChange = { tanggal = it; formError = null },
            label = { Text("Tanggal Event (cth: 2025-07-20)") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        OutlinedTextField(
            value = lokasi,
            onValueChange = { lokasi = it; formError = null },
            label = { Text("Lokasi") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        OutlinedTextField(
            value = penyelenggara,
            onValueChange = { penyelenggara = it; formError = null },
            label = { Text("Penyelenggara") },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            singleLine = true
        )

        // Status Dropdown
        ExposedDropdownMenuBox(
            expanded = statusExpanded,
            onExpandedChange = { statusExpanded = !statusExpanded }
        ) {
            OutlinedTextField(
                value = SportEventStatus.fromValue(status).label,
                onValueChange = {},
                readOnly = true,
                label = { Text("Status") },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
            )
            ExposedDropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false }
            ) {
                SportEventStatus.entries.forEach { s ->
                    DropdownMenuItem(
                        text = { Text(s.label) },
                        onClick = {
                            status = s.value
                            statusExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (title.isBlank() || description.isBlank() || kategori.isBlank() ||
                    tanggal.isBlank() || lokasi.isBlank() || penyelenggara.isBlank()
                ) {
                    formError = "Semua field wajib diisi"
                    return@Button
                }
                isSubmitting = true
                formError = null
                onSubmit(
                    RequestSportEvent(
                        title = title,
                        description = description,
                        kategori = kategori,
                        tanggalEvent = tanggal,
                        lokasi = lokasi,
                        status = status,
                        penyelenggara = penyelenggara,
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.medium,
            enabled = !isSubmitting
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    if (initialTitle.isBlank()) "Simpan Event" else "Perbarui Event",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
