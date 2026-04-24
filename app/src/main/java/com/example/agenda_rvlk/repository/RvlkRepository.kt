package com.example.agenda_rvlk.repository
import com.example.agenda_rvlk.data.dao.ClientDao
import com.example.agenda_rvlk.data.dao.EvidenceDao
import com.example.agenda_rvlk.data.dao.ServiceDao
import com.example.agenda_rvlk.data.entity.ClientEntity
import com.example.agenda_rvlk.data.entity.EvidenceEntity
import com.example.agenda_rvlk.data.entity.ServiceEntity
import kotlinx.coroutines.flow.Flow

class RvlkRepository(
    private val clientDao: ClientDao,
    private val serviceDao: ServiceDao,
    private val evidenceDao: EvidenceDao
) {
    // ---- CLIENTES ----
    val allClients: Flow<List<ClientEntity>> = clientDao.getAllClients()

    suspend fun insertClient(client: ClientEntity) {
        clientDao.insertClient(client)
    }

    suspend fun getClientById(id: Int): ClientEntity? {
        return clientDao.getClientById(id)
    }

    // ---- SERVICIOS ----
    val activeServices: Flow<List<ServiceEntity>> = serviceDao.getActiveServices()

    fun getServicesForClient(clientId: Int): Flow<List<ServiceEntity>> {
        return serviceDao.getServicesByClient(clientId)
    }

    fun getServiceById(serviceId: Int): Flow<ServiceEntity?> {
        return serviceDao.getServiceById(serviceId)
    }

    suspend fun insertService(service: ServiceEntity) {
        serviceDao.insertService(service)
    }

    suspend fun deleteService(service: ServiceEntity) {
        serviceDao.deleteService(service)
    }

    // ---- EVIDENCIAS ----
    fun getEvidencesForService(serviceId: Int): Flow<List<EvidenceEntity>> {
        return evidenceDao.getEvidencesForService(serviceId)
    }

    suspend fun insertEvidence(evidence: EvidenceEntity) {
        evidenceDao.insertEvidence(evidence)
    }
}