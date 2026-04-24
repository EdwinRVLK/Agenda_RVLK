package com.example.agenda_rvlk.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.agenda_rvlk.viewmodel.ClientViewModel
import com.example.agenda_rvlk.viewmodel.ServiceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceFormScreen(
    clientViewModel: ClientViewModel,
    serviceViewModel: ServiceViewModel,
    onNavigateBack: () -> Unit
) {
    val clients by clientViewModel.clientsList.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    var selectedClientId by remember { mutableStateOf<Int?>(null) }
    var selectedClientName by remember { mutableStateOf("Selecciona un cliente...") }
    var deviceName by remember { mutableStateOf("") }
    var issueDescription by remember { mutableStateOf("") }

    // --- NUEVO: ESTADOS PARA LA FECHA ---
    var showDatePicker by remember { mutableStateOf(false) }
    // Por defecto sugerimos hoy + 2 días, pero ya se puede cambiar
    var expectedDelivery by remember { mutableStateOf(System.currentTimeMillis() + (86400000L * 2)) }

    var taskName by remember { mutableStateOf("") }
    var taskPrice by remember { mutableStateOf("") }
    val tasksList = remember { mutableStateListOf<Pair<String, Double>>() }
    var observations by remember { mutableStateOf("") }
    var recommendations by remember { mutableStateOf("") }

    val totalCost = tasksList.sumOf { it.second }

    // --- NUEVO: DIÁLOGO DEL CALENDARIO ---
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = expectedDelivery)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { expectedDelivery = it }
                    showDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Equipo") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Text("1. Datos Generales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

            item {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedClientName, onValueChange = {}, readOnly = true,
                        label = { Text("Cliente *") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        clients.forEach { client ->
                            DropdownMenuItem(
                                text = { Text(client.name) },
                                onClick = { selectedClientId = client.id; selectedClientName = client.name; expanded = false }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = deviceName, onValueChange = { deviceName = it },
                    label = { Text("Equipo (Ej. Laptop Dell Inspiron) *") }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            }

            item {
                OutlinedTextField(
                    value = issueDescription, onValueChange = { issueDescription = it },
                    label = { Text("Fallas reportadas *") }, modifier = Modifier.fillMaxWidth(), minLines = 3
                )
            }

            // --- NUEVO: CAMPO DE FECHA ---
            item {
                val formatter = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX"))
                OutlinedTextField(
                    value = formatter.format(Date(expectedDelivery)),
                    onValueChange = {},
                    readOnly = true, // Evita escribir letras
                    label = { Text("Fecha estimada de entrega") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Filled.DateRange, contentDescription = "Seleccionar fecha")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("2. Desglose de Tareas y Costos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = taskName, onValueChange = { taskName = it },
                        label = { Text("Nueva Tarea") }, modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = taskPrice, onValueChange = { taskPrice = it },
                        label = { Text("$") }, modifier = Modifier.width(80.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    IconButton(
                        onClick = {
                            val price = taskPrice.toDoubleOrNull() ?: 0.0
                            if (taskName.isNotBlank()) { tasksList.add(taskName to price); taskName = ""; taskPrice = "" }
                        }
                    ) { Icon(Icons.Filled.Add, contentDescription = "Añadir Tarea", tint = MaterialTheme.colorScheme.primary) }
                }
            }

            if (tasksList.isNotEmpty()) {
                items(tasksList.toList()) { task ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("- ${task.first}", modifier = Modifier.weight(1f))
                        Text("$${task.second}", fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { tasksList.remove(task) }) { Icon(Icons.Filled.Delete, tint = MaterialTheme.colorScheme.error, contentDescription = "") }
                    }
                }
            }

            item {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                    Text("Total estimado: $$totalCost", fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("3. Observaciones y Recomendaciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item { OutlinedTextField(value = observations, onValueChange = { observations = it }, label = { Text("Observaciones iniciales") }, modifier = Modifier.fillMaxWidth(), minLines = 2) }
            item { OutlinedTextField(value = recommendations, onValueChange = { recommendations = it }, label = { Text("Recomendaciones técnicas") }, modifier = Modifier.fillMaxWidth(), minLines = 2) }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (selectedClientId != null && deviceName.isNotBlank() && issueDescription.isNotBlank()) {
                            val tasksString = tasksList.joinToString(separator = "\n") { "- ${it.first}: $${it.second}" }
                            serviceViewModel.addService(
                                clientId = selectedClientId!!, deviceName = deviceName, issue = issueDescription,
                                expectedDelivery = expectedDelivery, // ENVIAMOS LA FECHA ELEGIDA
                                cost = totalCost, tasksJson = tasksString, observations = observations, recommendations = recommendations
                            )
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = selectedClientId != null && deviceName.isNotBlank() && issueDescription.isNotBlank()
                ) { Text("Ingresar Equipo al Taller") }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}