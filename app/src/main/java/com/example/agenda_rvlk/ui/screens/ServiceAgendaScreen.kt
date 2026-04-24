package com.example.agenda_rvlk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agenda_rvlk.viewmodel.ServiceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceAgendaScreen(
    viewModel: ServiceViewModel,
    onServiceClick: (Int) -> Unit // NUEVO: Para detectar cuando tocas un equipo
) {
    // Escuchamos los servicios activos en tiempo real
    val activeServices by viewModel.activeServicesList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Agenda de Taller") })
        }
    ) { innerPadding ->
        if (activeServices.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay equipos pendientes. ¡Día libre!", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activeServices) { service ->
                    ServiceCard(
                        deviceName = service.deviceName,
                        issue = service.issueDescription,
                        status = service.status,
                        deliveryDate = service.expectedDeliveryDate,
                        // NUEVO: Le pasamos el modificador para que se pueda tocar y abra el detalle
                        modifier = Modifier.clickable { onServiceClick(service.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceCard(
    deviceName: String,
    issue: String,
    status: String,
    deliveryDate: Long,
    modifier: Modifier = Modifier // NUEVO: Recibe el modificador
) {
    // Formateamos los milisegundos a una fecha legible (Ej: "24 abr 2026")
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX"))
    val dateString = formatter.format(Date(deliveryDate))

    Card(
        modifier = modifier.fillMaxWidth(), // NUEVO: Aplicamos el modificador aquí
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = deviceName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                // Etiqueta del estado
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = issue, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider() // Actualizado al estándar de Material 3
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Build,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Entrega estimada: $dateString",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}