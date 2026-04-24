package com.example.agenda_rvlk.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agenda_rvlk.viewmodel.ClientViewModel
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientListScreen(
    viewModel: ClientViewModel,
    onNavigateToForm: () -> Unit, // ¡Aquí faltaba la coma!
    onClientClick: (Int) -> Unit // NUEVO
) {
    // Aquí nos "enganchamos" a la base de datos en tiempo real
    val clients by viewModel.clientsList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mis Clientes") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToForm) {
                Icon(Icons.Filled.Add, contentDescription = "Nuevo Cliente")
            }
        }
    ) { innerPadding ->
        if (clients.isEmpty()) {
            // Pantalla vacía si aún no hay registros
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no tienes clientes registrados.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            // Lista optimizada para mostrar muchos clientes sin trabar el celular
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(clients) { client ->
                    // Le pasamos el modificador clickable a la tarjeta con el ID del cliente
                    ClientCard(
                        name = client.name,
                        phone = client.phone,
                        modifier = Modifier.clickable { onClientClick(client.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ClientCard(name: String, phone: String, modifier: Modifier = Modifier) {
    Card(
        // Aplicamos el modifier que recibe el clickable
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(text = phone, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}