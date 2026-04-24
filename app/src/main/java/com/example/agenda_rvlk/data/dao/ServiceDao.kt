package com.example.agenda_rvlk.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.agenda_rvlk.data.entity.ServiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    // Para tu Dashboard: Ver los servicios que NO están entregados
    @Query("SELECT * FROM services WHERE status != 'ENTREGADO' ORDER BY expectedDeliveryDate ASC")
    fun getActiveServices(): Flow<List<ServiceEntity>>

    // Para el perfil del cliente: Ver todo su historial de reparaciones
    @Query("SELECT * FROM services WHERE clientId = :clientId ORDER BY entryDate DESC")
    fun getServicesByClient(clientId: Int): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE id = :serviceId LIMIT 1")
    fun getServiceById(serviceId: Int): Flow<ServiceEntity?>

    // Insertar o actualizar un servicio
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity): Long

    @Delete
    suspend fun deleteService(service: ServiceEntity)
}