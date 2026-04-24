package com.example.agenda_rvlk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenda_rvlk.data.entity.ClientEntity
import com.example.agenda_rvlk.repository.RvlkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClientViewModel(private val repository: RvlkRepository) : ViewModel() {

    // Convertimos el Flow de Room en un StateFlow que Compose puede observar fácilmente.
    // Si agregas un cliente nuevo, esta lista se actualiza sola en la pantalla.
    val clientsList: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Función para guardar un cliente desde la interfaz
    fun addClient(name: String, phone: String, email: String, address: String) {
        val newClient = ClientEntity(
            name = name,
            phone = phone,
            email = email,
            address = address
        )
        // Lanzamos la tarea en segundo plano
        viewModelScope.launch {
            repository.insertClient(newClient)
        }
    }
}