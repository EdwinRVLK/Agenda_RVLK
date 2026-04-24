package com.example.agenda_rvlk.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.agenda_rvlk.viewmodel.ClientViewModel
import com.example.agenda_rvlk.viewmodel.ServiceViewModel
import java.io.File // Necesario para leer archivos locales

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceDetailScreen(
    serviceId: Int,
    clientViewModel: ClientViewModel,
    serviceViewModel: ServiceViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val service by serviceViewModel.getServiceById(serviceId).collectAsState(initial = null)
    val clients by clientViewModel.clientsList.collectAsState()
    val client = clients.find { it.id == service?.clientId }
    val evidences by serviceViewModel.getEvidencesForService(serviceId).collectAsState(initial = emptyList())

    var techNotesState by remember(service) { mutableStateOf(service?.technicalNotes ?: "") }
    var recommendationsState by remember(service) { mutableStateOf(service?.recommendations ?: "") }

    var showPhotoDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var currentPhotoType by remember { mutableStateOf("ANTES") }
    var statusExpanded by remember { mutableStateOf(false) }
    val statusesList = listOf("PENDIENTE", "EN PROCESO", "TERMINADO", "ENTREGADO")

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            uri?.let {
                // PASO CLAVE: Guardamos una copia local de la imagen
                val localPath = serviceViewModel.saveImageToInternalStorage(context, it)
                if (localPath != null) {
                    serviceViewModel.addEvidence(
                        serviceId = serviceId,
                        uri = localPath, // Guardamos la ruta del archivo, no el content://
                        description = "Evidencia: $currentPhotoType",
                        type = currentPhotoType
                    )
                } else {
                    Toast.makeText(context, "Error al procesar imagen", Toast.LENGTH_SHORT).show()
                }
            }
        }
    )

    // --- DIÁLOGOS (Foto y Eliminar) ---
    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Adjuntar Evidencia") },
            text = {
                Column {
                    Text("Selecciona el tipo de foto:")
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf("ANTES", "DURANTE", "DESPUÉS").forEach { type ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RadioButton(selected = currentPhotoType == type, onClick = { currentPhotoType = type })
                            Text(type)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showPhotoDialog = false
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Abrir Galería") }
            },
            dismissButton = { TextButton(onClick = { showPhotoDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Borrar Servicio") },
            text = { Text("¿Estás seguro de que quieres eliminar este servicio de RVLK Tech?") },
            confirmButton = {
                TextButton(onClick = {
                    service?.let { serviceViewModel.deleteService(it); onNavigateBack() }
                    showDeleteDialog = false
                }) { Text("Borrar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hoja de Trabajo") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = {
                        service?.let { s ->
                            client?.let { c ->
                                serviceViewModel.generateServicePDF(context, s, c, evidences)
                            }
                        }
                    }) { Icon(Icons.Filled.PictureAsPdf, null, tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPhotoDialog = true },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Adjuntar Foto") }
            )
        }
    ) { innerPadding ->
        val currentService = service
        if (currentService == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // 1. INFO GENERAL
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(client?.name ?: "Cliente...", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Equipo: ${currentService.deviceName}", style = MaterialTheme.typography.bodyLarge)
                            Text("Falla inicial: ${currentService.issueDescription}", style = MaterialTheme.typography.bodyMedium)
                            if (currentService.initialObservations.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Obs. de Entrada: ${currentService.initialObservations}", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = !statusExpanded }) {
                                OutlinedTextField(
                                    value = currentService.status, onValueChange = {}, readOnly = true,
                                    label = { Text("Estado de Reparación") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                                    statusesList.forEach { st ->
                                        DropdownMenuItem(text = { Text(st) }, onClick = {
                                            serviceViewModel.updateServiceStatus(currentService, st)
                                            statusExpanded = false
                                        })
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. REPORTE TÉCNICO
                item {
                    Text("Informe de Trabajo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = techNotesState,
                                onValueChange = { techNotesState = it },
                                label = { Text("Notas del Técnico (Hallazgos)") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )
                            OutlinedTextField(
                                value = recommendationsState,
                                onValueChange = { recommendationsState = it },
                                label = { Text("Recomendaciones al Cliente") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                            val hasChanges = techNotesState != currentService.technicalNotes || recommendationsState != currentService.recommendations
                            Button(
                                onClick = {
                                    serviceViewModel.updateServiceReport(currentService, techNotesState, recommendationsState)
                                    Toast.makeText(context, "Reporte guardado", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.align(Alignment.End),
                                enabled = hasChanges
                            ) {
                                Icon(Icons.Filled.Done, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Guardar Reporte")
                            }
                        }
                    }
                }

                // 3. COSTOS
                if (currentService.tasksJson.isNotBlank()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Costos:", fontWeight = FontWeight.Bold)
                                Text(currentService.tasksJson)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                Text("Total: $${currentService.totalCost}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 4. EVIDENCIAS FOTOGRÁFICAS (Con carga de archivo local)
                item { Text("Fotos de Evidencia", fontWeight = FontWeight.Bold) }
                items(evidences) { ev ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = if (ev.imageUri.startsWith("/")) File(ev.imageUri) else ev.imageUri,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp).clip(MaterialTheme.shapes.small),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(ev.type, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(ev.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}