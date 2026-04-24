package com.example.agenda_rvlk.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agenda_rvlk.viewmodel.ServiceViewModel

@Composable
fun DashboardScreen(
    serviceViewModel: ServiceViewModel,
    onNavigateToNewClient: () -> Unit,
    onNavigateToAgenda: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Observamos la base de datos en tiempo real
    val activeServices by serviceViewModel.activeServicesList.collectAsState()

    // Calculamos los datos para las tarjetas
    val equiposEnTaller = activeServices.size.toString()
    // Contamos los que ya marcaste como listos para entregar
    val paraEntregar = activeServices.count { it.status == "TERMINADO" }.toString()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Resumen del Taller",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "En Taller (Activos)",
                value = equiposEnTaller,
                color = MaterialTheme.colorScheme.secondaryContainer
            )
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Listos para Entregar",
                value = paraEntregar,
                color = MaterialTheme.colorScheme.tertiaryContainer
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Acciones Rápidas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Button(
            onClick = onNavigateToNewClient,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Registrar Nuevo Cliente")
        }

        OutlinedButton(
            onClick = onNavigateToAgenda,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Ver Agenda de Taller")
        }
    }
}

@Composable
fun SummaryCard(modifier: Modifier = Modifier, title: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}