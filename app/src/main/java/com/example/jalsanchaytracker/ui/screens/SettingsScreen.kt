package com.example.jalsanchaytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.jalsanchaytracker.data.model.UserProfile
import com.example.jalsanchaytracker.ui.theme.*
import com.example.jalsanchaytracker.viewmodel.MainViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.AccountCircle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    userProfile: UserProfile?,
    onEditProfile: () -> Unit,
    onAboutDeveloper: () -> Unit,
    onResetData: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    
    val evaporationInfo by viewModel.evaporationInfo.collectAsState()
    var tempInput by remember(userProfile) { mutableStateOf(userProfile?.avgTemperature?.toString() ?: "25") }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout?") },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onLogout()
                        showLogoutDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = WaterCyan)
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = CardBackground,
            titleContentColor = TextWhite,
            textContentColor = SecondaryText
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data?") },
            text = { Text("This will permanently delete your profile and all rainfall records. This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = CardBackground,
            titleContentColor = TextWhite,
            textContentColor = SecondaryText
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark)
            )
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "Account",
                style = MaterialTheme.typography.titleMedium,
                color = WaterCyan,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SettingsItem(
                title = "Edit Profile",
                subtitle = "Name: ${userProfile?.userName ?: "N/A"} | Family: ${userProfile?.familyMembers ?: 1}",
                icon = Icons.Default.Edit,
                onClick = onEditProfile
            )

            SettingsItem(
                title = "Logout",
                subtitle = "Sign out of your account",
                icon = Icons.Default.Logout,
                onClick = { showLogoutDialog = true }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Data Management",
                style = MaterialTheme.typography.titleMedium,
                color = WaterCyan,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SettingsItem(
                title = "Reset Application",
                subtitle = "Delete all records and start fresh",
                icon = Icons.Default.DeleteForever,
                iconColor = ErrorRed,
                onClick = { showResetDialog = true }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Evaporation Settings",
                style = MaterialTheme.typography.titleMedium,
                color = WaterCyan,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Thermostat, contentDescription = null, tint = WaterCyan)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Average Temperature (°C)", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                    }
                    
                    OutlinedTextField(
                        value = tempInput,
                        onValueChange = { 
                            if (it.isEmpty() || it.toDoubleOrNull() != null) {
                                tempInput = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WaterCyan,
                            unfocusedBorderColor = SecondaryText.copy(alpha = 0.3f),
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        placeholder = { Text("e.g., 25", color = Color.Gray) }
                    )

                    Button(
                        onClick = {
                            val temp = tempInput.toDoubleOrNull()
                            if (temp != null && temp in 0.0..60.0) {
                                viewModel.updateAverageTemperature(temp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WaterCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Update & Calculate", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    if (tempInput.toDoubleOrNull() != null && (tempInput.toDoubleOrNull()!! < 0 || tempInput.toDoubleOrNull()!! > 60)) {
                        Text("Range: 0°C to 60°C", color = ErrorRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            evaporationInfo?.let { info ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WaterCyan.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ResultRow("Water Evaporated", "${"%.1f".format(info.evaporatedLiters)} Liters", Icons.Default.Water)
                        Spacer(modifier = Modifier.height(12.dp))
                        ResultRow("Net Water Saved", "${"%.1f".format(info.netSavedLiters)} Liters", Icons.Default.Eco)
                        
                        Text(
                            text = if (info.temperature > 30) "Higher temperatures increase evaporation." else "Cooler climates help preserve harvested water.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "About",
                style = MaterialTheme.typography.titleMedium,
                color = WaterCyan,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SettingsItem(
                title = "Jal-Sanchay Tracker",
                subtitle = "Version 1.0.0 - Every Drop Counts",
                icon = Icons.Default.Info,
                onClick = {}
            )

            SettingsItem(
                title = "About Developer",
                subtitle = "Learn more about the creator",
                icon = Icons.Default.AccountCircle,
                onClick = onAboutDeveloper
            )
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color = WaterCyan,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(iconColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            }
        }
    }
}

@Composable
fun ResultRow(label: String, value: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = WaterCyan, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        }
    }
}

