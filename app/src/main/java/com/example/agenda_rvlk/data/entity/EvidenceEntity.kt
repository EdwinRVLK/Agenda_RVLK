package com.example.agenda_rvlk.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evidences")
data class EvidenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceId: Int, // A qué servicio pertenece esta foto
    val imageUri: String, // La ruta local del archivo en tu teléfono
    val description: String, // Ej: "Estado de la pasta térmica al abrir"
    val type: String // "ANTES", "DURANTE", "DESPUES"
)