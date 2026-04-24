package com.example.agenda_rvlk.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: Int,
    val deviceName: String,
    val issueDescription: String,
    val status: String = "PENDIENTE",
    val entryDate: Long = System.currentTimeMillis(),
    val expectedDeliveryDate: Long,
    val totalCost: Double = 0.0,
    val tasksJson: String = "",
    val initialObservations: String = "", // Lo que viste al recibirlo
    val technicalNotes: String = "",      // Lo que encontraste al abrirlo
    val recommendations: String = ""       // Lo que le sugieres al cliente
)