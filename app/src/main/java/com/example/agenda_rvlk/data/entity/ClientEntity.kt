package com.example.agenda_rvlk.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val address: String = "",
    val registrationDate: Long = System.currentTimeMillis() // Fecha en milisegundos
)