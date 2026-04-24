package com.example.agenda_rvlk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.agenda_rvlk.data.RvlkDatabase
import com.example.agenda_rvlk.repository.RvlkRepository
import com.example.agenda_rvlk.ui.navigation.Screen
import com.example.agenda_rvlk.ui.screens.ClientDetailScreen
import com.example.agenda_rvlk.ui.screens.ClientFormScreen
import com.example.agenda_rvlk.ui.screens.ClientListScreen
import com.example.agenda_rvlk.ui.screens.DashboardScreen
import com.example.agenda_rvlk.ui.screens.ServiceAgendaScreen
import com.example.agenda_rvlk.ui.screens.ServiceDetailScreen // NUEVO IMPORT
import com.example.agenda_rvlk.ui.screens.ServiceFormScreen
import com.example.agenda_rvlk.viewmodel.ClientViewModel
import com.example.agenda_rvlk.viewmodel.ServiceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialización de la base de datos y repositorio
        val database = RvlkDatabase.getDatabase(this)
        val repository = RvlkRepository(
            database.clientDao(),
            database.serviceDao(),
            database.evidenceDao()
        )

        // Factory para los ViewModels ya que requieren el repositorio
        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(ClientViewModel::class.java) ->
                        ClientViewModel(repository) as T
                    modelClass.isAssignableFrom(ServiceViewModel::class.java) ->
                        ServiceViewModel(repository) as T
                    else -> throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }

        setContent {
            val clientViewModel: ClientViewModel = viewModel(factory = viewModelFactory)
            val serviceViewModel: ServiceViewModel = viewModel(factory = viewModelFactory)

            Surface {
                RvlkTechApp(clientViewModel, serviceViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RvlkTechApp(
    clientViewModel: ClientViewModel,
    serviceViewModel: ServiceViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in listOf(Screen.Dashboard.route, Screen.Clients.route, Screen.Agenda.route)) {
                BottomNavigationBar(navController = navController, currentRoute = currentRoute)
            }
        },
        floatingActionButton = {
            when (currentRoute) {
                Screen.Dashboard.route -> {
                    FloatingActionButton(onClick = { navController.navigate(Screen.AddService.route) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Nuevo Servicio")
                    }
                }
                Screen.Clients.route -> {
                    FloatingActionButton(onClick = { navController.navigate(Screen.AddClient.route) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Nuevo Cliente")
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    serviceViewModel = serviceViewModel,
                    onNavigateToNewClient = { navController.navigate(Screen.AddClient.route) },
                    onNavigateToAgenda = { navController.navigate(Screen.Agenda.route) }
                )
            }

            composable(Screen.Clients.route) {
                ClientListScreen(
                    viewModel = clientViewModel,
                    onNavigateToForm = { navController.navigate(Screen.AddClient.route) },
                    onClientClick = { clientId -> navController.navigate(Screen.ClientDetail.createRoute(clientId)) }
                )
            }

            composable(Screen.AddClient.route) {
                ClientFormScreen(
                    viewModel = clientViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ClientDetail.route,
                arguments = listOf(navArgument("clientId") { type = NavType.IntType })
            ) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getInt("clientId") ?: 0
                ClientDetailScreen(
                    clientId = clientId,
                    clientViewModel = clientViewModel,
                    serviceViewModel = serviceViewModel,
                    onNavigateToService = { serviceId -> navController.navigate(Screen.ServiceDetail.createRoute(serviceId)) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ACTUALIZADO: Pasamos el clic para navegar al detalle del servicio
            composable(Screen.Agenda.route) {
                ServiceAgendaScreen(
                    viewModel = serviceViewModel,
                    onServiceClick = { serviceId -> navController.navigate(Screen.ServiceDetail.createRoute(serviceId)) }
                )
            }

            // NUEVO: La ruta para ver el detalle de un equipo y sus fotos
            composable(
                route = Screen.ServiceDetail.route,
                arguments = listOf(navArgument("serviceId") { type = NavType.IntType })
            ) { backStackEntry ->
                val serviceId = backStackEntry.arguments?.getInt("serviceId") ?: 0
                ServiceDetailScreen(
                    serviceId = serviceId,
                    clientViewModel = clientViewModel,
                    serviceViewModel = serviceViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AddService.route) {
                ServiceFormScreen(
                    clientViewModel = clientViewModel,
                    serviceViewModel = serviceViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Build, contentDescription = "Inicio") },
            label = { Text("Inicio") },
            selected = currentRoute == Screen.Dashboard.route,
            onClick = {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "Clientes") },
            label = { Text("Clientes") },
            selected = currentRoute == Screen.Clients.route,
            onClick = {
                navController.navigate(Screen.Clients.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.DateRange, contentDescription = "Agenda") },
            label = { Text("Agenda") },
            selected = currentRoute == Screen.Agenda.route,
            onClick = {
                navController.navigate(Screen.Agenda.route) {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
        )
    }
}