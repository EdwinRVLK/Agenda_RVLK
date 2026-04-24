package com.example.agenda_rvlk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agenda_rvlk.data.entity.ServiceEntity
import com.example.agenda_rvlk.viewmodel.ClientViewModel
import com.example.agenda_rvlk.viewmodel.ServiceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    clientId: Int,
    clientViewModel: ClientViewModel,
    serviceViewModel: ServiceViewModel,
    onNavigateToService: (Int) -> Unit, // NUEVO: Para poder abrir el servicio del historial
    onNavigateBack: () -> Unit
) {
    // Buscamos al cliente en la lista que ya tenemos cargada
    val clients by clientViewModel.clientsList.collectAsState()
    val client = clients.find { it.id == clientId }

    // Obtenemos su historial (se actualiza solo si agregas un nuevo servicio)
    val history by serviceViewModel.getHistoryForClient(clientId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil del Cliente") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (client == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Cargando cliente...")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Tarjeta de información del cliente
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(client.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(client.phone, style = MaterialTheme.typography.bodyMedium)
                        if (client.email.isNotBlank()) Text(client.email, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Historial de Servicios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            // Lista de sus reparaciones
            if (history.isEmpty()) {
                Text("Este cliente aún no tiene servicios registrados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(history) { service ->
                        // Hacemos que cada tarjeta del historial sea clicable
                        HistoryCard(
                            service = service,
                            modifier = Modifier.clickable { onNavigateToService(service.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryCard(service: ServiceEntity, modifier: Modifier = Modifier) {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX"))
    val dateString = formatter.format(Date(service.entryDate))

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(service.deviceName, fontWeight = FontWeight.Bold)
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = service.status,
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Falla: ${service.issueDescription}", style = MaterialTheme.typography.bodySmall, maxLines = 1)
            Text("Ingreso: $dateString | Total: $${service.totalCost}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}