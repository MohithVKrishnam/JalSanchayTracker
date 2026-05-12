package com.example.jalsanchaytracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jalsanchaytracker.data.model.UserProfile
import com.example.jalsanchaytracker.ui.components.AppTextField
import com.example.jalsanchaytracker.ui.components.OldStyleButton
import com.example.jalsanchaytracker.ui.theme.PrimaryBlue
import com.example.jalsanchaytracker.ui.theme.WaterCyan

@Composable
fun OnboardingScreen(
    initialProfile: UserProfile? = null,
    onSave: (String, Double, Double, Double, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialProfile?.userName ?: "") }
    var roofArea by remember { mutableStateOf(initialProfile?.roofArea?.toString() ?: "") }
    var tankCapacity by remember { mutableStateOf(initialProfile?.tankCapacity?.toString() ?: "") }
    var runoff by remember { mutableStateOf(initialProfile?.runoffCoefficient?.toString() ?: "0.85") }
    var familyMembers by remember { mutableStateOf(initialProfile?.familyMembers?.toString() ?: "1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (initialProfile == null) "Welcome to\nJal-Sanchay Tracker" else "Edit Your\nHarvesting Profile",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Text(
            text = if (initialProfile == null) "Let's set up your harvesting profile" else "Update your household details",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        AppTextField(
            label = "User Name",
            value = name,
            onValueChange = { name = it },
            placeholder = "Enter your name"
        )

        AppTextField(
            label = "Roof Area (sq.ft)",
            value = roofArea,
            onValueChange = { roofArea = it },
            placeholder = "e.g., 1000",
            keyboardType = KeyboardType.Number,
            helperText = "If your roof is 1000 sq.ft, enter 1000"
        )

        AppTextField(
            label = "Tank Capacity (Liters)",
            value = tankCapacity,
            onValueChange = { tankCapacity = it },
            placeholder = "e.g., 5000",
            keyboardType = KeyboardType.Number,
            helperText = "If your tank stores 5000 liters, enter 5000"
        )

        AppTextField(
            label = "Runoff Coefficient",
            value = runoff,
            onValueChange = { runoff = it },
            placeholder = "0.85",
            keyboardType = KeyboardType.Number,
            helperText = "Efficiency of water collection (Default: 0.85)"
        )

        AppTextField(
            label = "Family Members",
            value = familyMembers,
            onValueChange = { familyMembers = it },
            placeholder = "1",
            keyboardType = KeyboardType.Number,
            helperText = "Number of people in your household"
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(32.dp))

        OldStyleButton(
            text = "Save & Continue",
            onClick = {
                val roof = roofArea.toDoubleOrNull() ?: 0.0
                val tank = tankCapacity.toDoubleOrNull() ?: 0.0
                val coeff = runoff.toDoubleOrNull() ?: 0.85
                val members = familyMembers.toIntOrNull() ?: 1
                if (name.isNotBlank() && roof > 0 && tank > 0 && members >= 1) {
                    onSave(name, roof, tank, coeff, members)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}


