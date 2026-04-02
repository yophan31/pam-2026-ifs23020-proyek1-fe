package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper

data class TopAppBarMenuItem(
    val text: String,
    val icon: ImageVector,
    val route: String? = null,
    val onClick: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarComponent(
    navController: NavHostController,
    title: String,
    showBackButton: Boolean = true,
    customMenuItems: List<TopAppBarMenuItem> = emptyList(),
    elevation: Int = 4,
) {
    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = { RouteHelper.back(navController) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali"
                    )
                }
            }
        },
        actions = {
            if (customMenuItems.isNotEmpty()) {
                IconButton(onClick = { expanded = true }) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    customMenuItems.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.text) },
                            leadingIcon = { Icon(item.icon, contentDescription = item.text) },
                            onClick = {
                                expanded = false
                                item.onClick?.invoke()
                                    ?: item.route?.let { RouteHelper.to(navController, it) }
                            }
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
        )
    )
}
