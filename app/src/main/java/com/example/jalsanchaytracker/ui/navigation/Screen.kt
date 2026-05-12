package com.example.jalsanchaytracker.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object RainfallEntry : Screen("rainfall_entry")
    object History : Screen("history")
    object Reports : Screen("reports")
    object AiTips : Screen("ai_tips")
    object StaticTips : Screen("static_tips")
    object Settings : Screen("settings")
    object AboutDeveloper : Screen("about_developer")
    object Chatbot : Screen("chatbot")
}

