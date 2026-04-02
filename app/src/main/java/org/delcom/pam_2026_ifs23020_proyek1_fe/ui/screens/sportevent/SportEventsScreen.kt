package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.SportEventKategori
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.sportevent.data.SportEventStatus
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.ErrorUI
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.SportEventCard
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventViewModel
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventsUIState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportEventsScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    sportEventViewModel: SportEventViewModel,
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiState by sportEventViewModel.uiStateFlow.collectAsState()

    var authToken by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var showFilterSheet by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf("") }
    var selectedKategori by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    // Detect infinite scroll: load more when near end
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 3 && total > 0
        }
    }

    LaunchedEffect(uiStateAuth.auth) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
            sportEventViewModel.getSportEvents(authToken, resetPage = true)
        } else if (uiStateAuth.auth is AuthUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, removeBackStack = true)
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && uiState.hasMoreData && !uiState.isLoadingMore && authToken.isNotEmpty()) {
            sportEventViewModel.loadMoreSportEvents(authToken)
        }
    }

    val sheetState = rememberModalBottomSheetState()

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
        ) {
            FilterSheetContent(
                selectedStatus = selectedStatus,
                selectedKategori = selectedKategori,
                onStatusChange = { selectedStatus = it },
                onKategoriChange = { selectedKategori = it },
                onApply = {
                    showFilterSheet = false
                    sportEventViewModel.getSportEvents(
                        token = authToken,
                        search = searchQuery,
                        status = selectedStatus,
                        kategori = selectedKategori,
                        resetPage = true
                    )
                },
                onReset = {
                    selectedStatus = ""
                    selectedKategori = ""
                    showFilterSheet = false
                    sportEventViewModel.getSportEvents(
                        token = authToken,
                        search = searchQuery,
                        resetPage = true
                    )
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBarComponent(
                navController = navController,
                title = "Daftar Sport Event",
                showBackButton = false,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.SportEventsAdd.path) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Event", tint = MaterialTheme.colorScheme.onPrimary)
            }
        },
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Search + Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari event...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                )
                // Filter button
                val hasFilter = selectedStatus.isNotEmpty() || selectedKategori.isNotEmpty()
                IconButton(
                    onClick = { showFilterSheet = true },
                ) {
                    BadgedBox(
                        badge = {
                            if (hasFilter) Badge()
                        }
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = if (hasFilter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Search button
            Button(
                onClick = {
                    sportEventViewModel.getSportEvents(
                        token = authToken,
                        search = searchQuery,
                        status = selectedStatus,
                        kategori = selectedKategori,
                        resetPage = true
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Cari")
            }

            // Active filter chips
            if (selectedStatus.isNotEmpty() || selectedKategori.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    if (selectedStatus.isNotEmpty()) {
                        FilterChip(
                            selected = true,
                            onClick = {
                                selectedStatus = ""
                                sportEventViewModel.getSportEvents(authToken, searchQuery, "", selectedKategori, resetPage = true)
                            },
                            label = { Text(selectedStatus) }
                        )
                    }
                    if (selectedKategori.isNotEmpty()) {
                        FilterChip(
                            selected = true,
                            onClick = {
                                selectedKategori = ""
                                sportEventViewModel.getSportEvents(authToken, searchQuery, selectedStatus, "", resetPage = true)
                            },
                            label = { Text(selectedKategori) }
                        )
                    }
                }
            }

            // List
            when (val eventsState = uiState.sportEvents) {
                is SportEventsUIState.Loading -> LoadingUI()
                is SportEventsUIState.Error -> ErrorUI(
                    message = eventsState.message,
                    onRetry = {
                        sportEventViewModel.getSportEvents(authToken, resetPage = true)
                    }
                )
                is SportEventsUIState.Success -> {
                    if (eventsState.data.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Belum ada event",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(eventsState.data, key = { it.id }) { event ->
                                SportEventCard(
                                    event = event,
                                    onClick = {
                                        navController.navigate("sport-events/${event.id}")
                                    }
                                )
                            }

                            // Infinite scroll loader
                            if (uiState.isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                    }
                                }
                            }

                            if (!uiState.hasMoreData && eventsState.data.isNotEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Semua data telah dimuat",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSheetContent(
    selectedStatus: String,
    selectedKategori: String,
    onStatusChange: (String) -> Unit,
    onKategoriChange: (String) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            "Filter Event",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text("Status", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedStatus.isEmpty(),
                onClick = { onStatusChange("") },
                label = { Text("Semua") }
            )
            SportEventStatus.entries.forEach { s ->
                FilterChip(
                    selected = selectedStatus == s.value,
                    onClick = { onStatusChange(if (selectedStatus == s.value) "" else s.value) },
                    label = { Text(s.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Kategori", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Row 1
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedKategori.isEmpty(),
                    onClick = { onKategoriChange("") },
                    label = { Text("Semua") }
                )
                SportEventKategori.entries.take(3).forEach { k ->
                    FilterChip(
                        selected = selectedKategori == k.label,
                        onClick = { onKategoriChange(if (selectedKategori == k.label) "" else k.label) },
                        label = { Text(k.label) }
                    )
                }
            }
            // Row 2
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportEventKategori.entries.drop(3).forEach { k ->
                    FilterChip(
                        selected = selectedKategori == k.label,
                        onClick = { onKategoriChange(if (selectedKategori == k.label) "" else k.label) },
                        label = { Text(k.label) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Reset")
            }
            Button(
                onClick = onApply,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Terapkan")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
