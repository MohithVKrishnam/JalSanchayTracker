package com.example.jalsanchaytracker.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class ConservationTip(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val category: String
)

object TipsConstants {
    val allTips = listOf(
        ConservationTip("Clean Roof Regularly", "Ensure your roof is free of leaves, dust, and debris to maintain water quality.", Icons.Default.CleaningServices, "Maintenance"),
        ConservationTip("Cover Storage Tanks", "Keep your tanks covered to prevent algae growth and mosquito breeding.", Icons.Default.CloudDownload, "Storage"),
        ConservationTip("Reuse for Gardening", "Rainwater is excellent for plants as it is free of chlorine and other chemicals.", Icons.Default.LocalFlorist, "Reuse"),
        ConservationTip("Install First-Flush Filters", "This helps divert the first few minutes of rainfall which contains the most pollutants.", Icons.Default.FilterAlt, "Maintenance"),
        ConservationTip("Check for Leaks", "Regularly inspect pipes and tank walls for any cracks or leaks to avoid wastage.", Icons.Default.Build, "Maintenance"),
        ConservationTip("Use a Mesh Filter", "Install a fine mesh at the entry point of the tank to catch smaller particles.", Icons.Default.FilterList, "Maintenance"),
        ConservationTip("Clean Catchment Area", "Avoid using toxic paints or chemicals on the roof area used for harvesting.", Icons.Default.Brush, "Maintenance"),
        ConservationTip("Monitor Tank Levels", "Keep track of how much water you have to plan its usage efficiently.", Icons.Default.Speed, "Monitoring"),
        ConservationTip("Proper Overflow System", "Ensure the overflow pipe is directed away from the house foundation.", Icons.Default.OpenInNew, "Storage"),
        ConservationTip("Season-ready Cleaning", "Before the monsoon starts, do a thorough cleaning of the entire system.", Icons.Default.Schedule, "Maintenance"),
        ConservationTip("Drip Irrigation", "Use harvested water with drip irrigation for maximum efficiency in your garden.", Icons.Default.Water, "Gardening"),
        ConservationTip("Wash Vehicles with Buckets", "Avoid using hoses; use a bucket of harvested water instead.", Icons.Default.DirectionsCar, "Conservation"),
        ConservationTip("Mulch Your Garden", "Mulching helps retain soil moisture, reducing the need for frequent watering.", Icons.Default.Grass, "Gardening"),
        ConservationTip("Sweep Driveways", "Use a broom instead of a hose to clean driveways and sidewalks.", Icons.Default.CleaningServices, "Conservation"),
        ConservationTip("Shorten Showers", "Reducing shower time by just a few minutes saves thousands of liters annually.", Icons.Default.Shower, "Conservation"),
        ConservationTip("Fix Dripping Faucets", "A single dripping faucet can waste over 50 liters of water a day.", Icons.Default.Settings, "Maintenance"),
        ConservationTip("Full Loads Only", "Run dishwashers and washing machines only when they are fully loaded.", Icons.Default.SettingsInputComponent, "Conservation"),
        ConservationTip("Native Plants", "Grow native plants that are adapted to your local rainfall and require less water.", Icons.Default.Nature, "Gardening"),
        ConservationTip("Graywater Reuse", "Reuse water from sinks and showers (if safe) for flushing toilets.", Icons.Default.Recycling, "Reuse"),
        ConservationTip("Smart Landscaping", "Design your landscape to direct runoff towards recharge pits or gardens.", Icons.Default.Landscape, "Runoff"),
        ConservationTip("Dual-Flush Toilets", "Install dual-flush toilets to significantly reduce water used for flushing.", Icons.Default.Wc, "Conservation"),
        ConservationTip("Low-Flow Aerators", "Install low-flow aerators on faucets to reduce water flow without losing pressure.", Icons.Default.Air, "Conservation"),
        ConservationTip("Water Plants Early", "Watering in the early morning reduces evaporation loss.", Icons.Default.WbSunny, "Gardening"),
        ConservationTip("Collect AC Condensate", "The water from your AC unit can be collected and used for plants.", Icons.Default.AcUnit, "Reuse"),
        ConservationTip("Use Pressure Cookers", "They use less water and energy compared to open-pot boiling.", Icons.Default.SoupKitchen, "Conservation"),
        ConservationTip("Scrape, Don't Rinse", "Scrape food off plates instead of rinsing them before washing.", Icons.Default.Restaurant, "Conservation"),
        ConservationTip("Recharge Ground Water", "Direct excess rainwater into a recharge well to replenish the water table.", Icons.Default.VerticalAlignBottom, "Runoff"),
        ConservationTip("Transparent Pipes", "Use transparent sections in pipes to visually check for flow and debris.", Icons.Default.Visibility, "Monitoring"),
        ConservationTip("De-silt Tanks", "Remove accumulated silt from the bottom of your storage tanks annually.", Icons.Default.AutoDelete, "Maintenance"),
        ConservationTip("Paint Tanks Light Colors", "Light colors reflect sunlight and keep the stored water cooler.", Icons.Default.Palette, "Storage"),
        ConservationTip("Check Roof Gutters", "Ensure gutters have a proper slope to avoid stagnant water pools.", Icons.Default.Architecture, "Maintenance"),
        ConservationTip("Use Bio-friendly Soaps", "If reusing wash water, use biodegradable soaps to protect your soil.", Icons.Default.Eco, "Gardening"),
        ConservationTip("Community Harvesting", "Encourage neighbors to start harvesting to increase local water security.", Icons.Default.Groups, "Social"),
        ConservationTip("Track Rainfall Data", "Consistent logging helps you understand your harvesting potential better.", Icons.Default.InsertChart, "Monitoring"),
        ConservationTip("Insulate Water Pipes", "Prevents pipes from bursting in winter and keeps water at a steady temp.", Icons.Default.Hardware, "Maintenance"),
        ConservationTip("Use a Trigger Nozzle", "If using a hose, use a trigger nozzle to stop flow instantly.", Icons.Default.HdrAuto, "Conservation"),
        ConservationTip("Pool Covers", "If you have a pool, use a cover to reduce evaporation by up to 90%.", Icons.Default.Pool, "Conservation"),
        ConservationTip("Check Underground Tanks", "Inspect for root intrusions or structural cracks every few years.", Icons.Default.SettingsInputComposite, "Storage"),
        ConservationTip("Divert Stormwater", "Prevent stormwater from entering sewer systems; divert it to greenery.", Icons.Default.SouthEast, "Runoff"),
        ConservationTip("Education and Awareness", "Teach children about water cycles and the value of every drop.", Icons.Default.School, "Social"),
        ConservationTip("Use Rain Barrels", "Small-scale barrels are great for secondary storage near gardens.", Icons.Default.Inventory, "Storage"),
        ConservationTip("Optimize Runoff", "Use concrete or tiled roofs for the best quality runoff collection.", Icons.Default.Home, "Runoff"),
        ConservationTip("Leaf Guards", "Install leaf guards on gutters to prevent blockages.", Icons.Default.Shield, "Maintenance"),
        ConservationTip("Water-Efficient Appliances", "When buying new, look for high-star water efficiency ratings.", Icons.Default.ShoppingBag, "Conservation"),
        ConservationTip("Regular System Audit", "Conduct a full walk-through of your harvesting system once a month.", Icons.Default.Checklist, "Maintenance"),
        ConservationTip("Soil Aeration", "Aerate your soil so it can absorb rainwater more effectively.", Icons.Default.NaturePeople, "Runoff"),
        ConservationTip("Prevent Soil Erosion", "Use ground covers to prevent soil from washing into recharge pits.", Icons.Default.Terrain, "Runoff"),
        ConservationTip("Timed Sprinklers", "If using sprinklers, use timers to avoid over-watering.", Icons.Default.Timer, "Gardening"),
        ConservationTip("Report Local Leaks", "If you see a public water leak, report it to authorities immediately.", Icons.Default.NotificationImportant, "Social"),
        ConservationTip("Value Every Drop", "Remember that clean water is a finite and precious resource.", Icons.Default.VolunteerActivism, "Philosophy")
    )
}

