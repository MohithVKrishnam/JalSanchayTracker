package com.example.jalsanchaytracker.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jalsanchaytracker.data.model.*
import com.example.jalsanchaytracker.ui.navigation.Screen
import com.example.jalsanchaytracker.ui.theme.*
import com.example.jalsanchaytracker.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val userProfile by viewModel.userProfile.collectAsState()
    val totalSaved by viewModel.totalHarvested.collectAsState(initial = 0.0)
    val stats by viewModel.stats.collectAsState()
    val insights by viewModel.insights.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val usageSuggestions by viewModel.usageSuggestions.collectAsState()
    val quote by viewModel.dailyQuote.collectAsState()

    var showGoalDialog by remember { mutableStateOf(false) }

    val tankCapacity = userProfile?.tankCapacity ?: 5000.0
    val savedLiters = totalSaved ?: 0.0
    val currentTankLevel = savedLiters.coerceAtMost(tankCapacity)
    val tankPercentage = if (tankCapacity > 0) (currentTankLevel / tankCapacity).toFloat() else 0f
    
    val familyMembers = userProfile?.familyMembers ?: 1
    val totalDailyReq = familyMembers * 40.0
    val waterDays = if (totalDailyReq > 0) (savedLiters / totalDailyReq).toInt() else 0
    val waterWealthScore = ((savedLiters / tankCapacity) * 100).coerceIn(0.0, 100.0).toInt()

    // Milestone logic
    var showMilestone by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(tankPercentage) {
        val p = (tankPercentage * 100).toInt()
        when (p) {
            25, 50, 75 -> showMilestone = "Tank $p% filled!"
            100 -> showMilestone = "Tank Fully filled!"
        }
        if (showMilestone != null) {
            delay(3000)
            showMilestone = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .verticalScroll(scrollState)
                .padding(20.dp)
        ) {
            // 1. Welcome Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Hello, ${userProfile?.userName ?: "Friend"}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = "Your Water Wealth is growing!",
                        style = MaterialTheme.typography.bodySmall,
                        color = WaterCyan
                    )
                    
                    if ((userProfile?.currentStreak ?: 0) > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        StreakChip(userProfile?.currentStreak ?: 0)
                    }
                }
                IconButton(
                    onClick = { onNavigate(Screen.Settings.route) },
                    modifier = Modifier.background(CardBackground, CircleShape)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextWhite)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            EcoQuoteBanner(quote)
            Spacer(modifier = Modifier.height(24.dp))

            // 2. Water Wealth Impact Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).background(GreenAccent.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Eco, contentDescription = null, tint = GreenAccent)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Water Wealth Impact", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                        Text("Supports your family for $waterDays days", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Goals & Achievements Row
            AchievementSection(achievements)
            Spacer(modifier = Modifier.height(24.dp))
            
            SavingGoalCard(
                current = savedLiters,
                goal = userProfile?.monthlyGoal ?: 5000.0,
                onEditGoal = { showGoalDialog = true }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Info Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                InfoCard(
                    modifier = Modifier.weight(1f),
                    label = "Roof Area",
                    value = "${userProfile?.roofArea?.toInt() ?: 0} sq.ft",
                    icon = Icons.Default.Architecture,
                    iconColor = WaterCyan
                )
                InfoCard(
                    modifier = Modifier.weight(1f),
                    label = "Total Saved",
                    value = "${savedLiters.toInt()} L",
                    icon = Icons.Default.WaterDrop,
                    iconColor = PrimaryBlue
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Stats Section
            StatsSection(stats)
            Spacer(modifier = Modifier.height(32.dp))

            // 4. Tank Level Section
            Text("Tank Level", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextWhite)
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${(tankPercentage * 100).toInt()}% Full",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = WaterCyan
                        )
                        Text(
                            text = "${currentTankLevel.toInt()} / ${tankCapacity.toInt()} Liters",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onNavigate(Screen.History.route) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = WaterCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("History", color = TextWhite, fontSize = 14.sp)
                        }
                    }
                    
                    Box(modifier = Modifier.size(width = 100.dp, height = 150.dp)) {
                        RealisticWaterTank(
                            currentLiters = currentTankLevel,
                            maxLiters = tankCapacity,
                            percentage = tankPercentage
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            InsightSection(insights)
            Spacer(modifier = Modifier.height(24.dp))
            UsageSuggestions(usageSuggestions)
            Spacer(modifier = Modifier.height(32.dp))

            // 5. Explore & Add Section
            Text("Explore & Add", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextWhite)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Add Rainfall",
                    icon = Icons.Default.Add,
                    iconColor = WaterCyan,
                    onClick = { onNavigate(Screen.RainfallEntry.route) }
                )
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Monthly Reports",
                    icon = Icons.Default.Assessment,
                    iconColor = GreenAccent,
                    onClick = { onNavigate(Screen.Reports.route) }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Conservation Tips",
                    icon = Icons.Default.AutoAwesome,
                    iconColor = PrimaryBlue,
                    onClick = { onNavigate(Screen.AiTips.route) }
                )
                ActionCard(
                    modifier = Modifier.weight(1f),
                    title = "Weather Assistant",
                    icon = Icons.Default.Cloud,
                    iconColor = WaterCyan,
                    onClick = { onNavigate(Screen.Chatbot.route) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            EducationSection()
            Spacer(modifier = Modifier.height(40.dp))
        }

        // Milestone Popup
        AnimatedVisibility(
            visible = showMilestone != null,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            showMilestone?.let { text ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WaterCyan),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        text = text,
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showGoalDialog) {
            EditGoalDialog(
                currentGoal = userProfile?.monthlyGoal ?: 5000.0,
                onDismiss = { showGoalDialog = false },
                onSave = {
                    viewModel.updateMonthlyGoal(it)
                    showGoalDialog = false
                }
            )
        }
    }
}

@Composable
fun EditGoalDialog(
    currentGoal: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var goalInput by remember { mutableStateOf(currentGoal.toInt().toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Monthly Goal", color = TextWhite) },
        text = {
            Column {
                Text(
                    "Set your target water saving goal in liters for this month.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = {
                        if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                            goalInput = it
                            error = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Goal (Liters)", color = WaterCyan) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = WaterCyan,
                        unfocusedBorderColor = SecondaryText.copy(alpha = 0.3f)
                    ),
                    singleLine = true,
                    isError = error != null
                )
                if (error != null) {
                    Text(
                        text = error!!,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val goal = goalInput.toDoubleOrNull()
                    if (goal == null || goal <= 0) {
                        error = "Please enter a valid goal in liters"
                    } else {
                        onSave(goal)
                    }
                }
            ) {
                Text("Save", color = WaterCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SecondaryText)
            }
        },
        containerColor = CardBackground,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun StreakChip(streak: Int) {
    Surface(
        color = WaterCyan.copy(alpha = 0.1f),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, WaterCyan.copy(alpha = 0.3f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("$streak Day Streak", style = MaterialTheme.typography.labelSmall, color = TextWhite)
        }
    }
}

@Composable
fun EcoQuoteBanner(quote: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground.copy(alpha = 0.5f))
    ) {
        Text(
            text = "\"$quote\"",
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = WaterCyan,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun AchievementSection(achievements: List<Achievement>) {
    Column {
        Text("Achievements", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(achievements) { achievement ->
                Card(
                    modifier = Modifier.size(width = 140.dp, height = 100.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (achievement.isUnlocked) WaterCyan.copy(alpha = 0.1f) else CardBackground
                    ),
                    border = if (achievement.isUnlocked) androidx.compose.foundation.BorderStroke(1.dp, WaterCyan.copy(alpha = 0.3f)) else null
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            achievement.icon,
                            contentDescription = null,
                            tint = if (achievement.isUnlocked) WaterCyan else SecondaryText,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = achievement.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (achievement.isUnlocked) TextWhite else SecondaryText,
                            textAlign = TextAlign.Center
                        )
                        if (!achievement.isUnlocked) {
                            Text(
                                text = "${achievement.requirement.toInt()}L",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavingGoalCard(current: Double, goal: Double, onEditGoal: () -> Unit) {
    val progress = (current / goal).coerceIn(0.0, 1.0).toFloat()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxSize(),
                    color = WaterCyan,
                    strokeWidth = 6.dp,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
                Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextWhite)
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Monthly Saving Goal", style = MaterialTheme.typography.titleMedium, color = TextWhite)
                Text("${current.toInt()} / ${goal.toInt()} Liters", style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            }
            IconButton(onClick = onEditGoal) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Goal", tint = SecondaryText, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun StatsSection(stats: RainfallStats) {
    Column {
        Text("Rainfall Statistics", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatMiniCard(Modifier.weight(1f), "Highest", "${stats.highestRainfall.toInt()}mm", Icons.Default.VerticalAlignTop)
            StatMiniCard(Modifier.weight(1f), "Average", "${stats.averageRainfall.toInt()}mm", Icons.Default.HorizontalRule)
            StatMiniCard(Modifier.weight(1f), "Rainy Days", "${stats.totalRainyDays}", Icons.Default.Cloud)
        }
    }
}

@Composable
fun StatMiniCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = CardBackground)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, null, tint = WaterCyan, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = SecondaryText, fontSize = 10.sp)
            Text(value, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InsightSection(insights: List<Insight>) {
    if (insights.isEmpty()) return
    Column {
        Text("Smart Insights", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        insights.forEach { insight ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(insight.icon, null, tint = WaterCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(insight.title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                        Text(insight.description, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                    }
                }
            }
        }
    }
}

@Composable
fun UsageSuggestions(suggestions: List<Insight>) {
    if (suggestions.isEmpty()) return
    Column {
        Text("Water Usage Suggestions", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(suggestions) { suggestion ->
                Card(
                    modifier = Modifier.size(width = 200.dp, height = 100.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(suggestion.icon, null, tint = GreenAccent, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(suggestion.title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                            Text(suggestion.description, style = MaterialTheme.typography.labelSmall, color = SecondaryText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EducationSection() {
    var expandedRunoff by remember { mutableStateOf(false) }
    var expandedCatchment by remember { mutableStateOf(false) }

    Column {
        Text("Educational Guide", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        
        EduCard("What is Runoff Coefficient?", "It represents the proportion of rainfall that flows off a surface. A value of 0.85 means 85% of rain is collected.", expandedRunoff) { expandedRunoff = !expandedRunoff }
        Spacer(modifier = Modifier.height(8.dp))
        EduCard("Catchment Area Explained", "The area (usually your roof) where rain falls and is collected. Larger areas harvest more water.", expandedCatchment) { expandedCatchment = !expandedCatchment }
    }
}

@Composable
fun EduCard(title: String, content: String, expanded: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = SecondaryText)
            }
            AnimatedVisibility(visible = expanded) {
                Text(content, style = MaterialTheme.typography.bodySmall, color = SecondaryText, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = SecondaryText)
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextWhite)
        }
    }
}

@Composable
fun ActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = if (subtitle != null) modifier.wrapContentHeight() else modifier.height(120.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(iconColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = TextWhite)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RealisticWaterTank(currentLiters: Double, maxLiters: Double, percentage: Float) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(2000, easing = FastOutSlowInEasing)
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Tank Outer Shell
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.3f))
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
        ) {
            // Water Filling
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val fillHeight = height * animatedPercentage
                
                val path = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, height - fillHeight)
                    
                    val waveAmplitude = size.width * 0.05f
                    val waveFrequency = 0.05f
                    for (x in 0..width.toInt()) {
                        val y = height - fillHeight + waveAmplitude * sin(waveFrequency * x + waveOffset)
                        lineTo(x.toFloat(), y)
                    }
                    
                    lineTo(width, height)
                    close()
                }
                
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(WaterCyan.copy(alpha = 0.9f), PrimaryBlue)
                    )
                )
            }
        }
    }
}

