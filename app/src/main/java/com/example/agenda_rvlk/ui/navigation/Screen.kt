package com.example.agenda_rvlk.ui.navigation
sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Clients : Screen("clients")
    object AddClient : Screen("add_client")
    object Agenda : Screen("agenda")
    object AddService : Screen("add_service")
    // Agrega esto dentro de tu sealed class Screen
    object ClientDetail : Screen("client_detail/{clientId}") {
        fun createRoute(clientId: Int) = "client_detail/$clientId"
    }

    object ServiceDetail : Screen("service_detail/{serviceId}") {
        fun createRoute(serviceId: Int) = "service_detail/$serviceId"
    }
}