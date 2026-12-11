package ua.kpi.biogasmonitorapp_pw2.data

import kotlinx.coroutines.flow.Flow
import ua.kpi.biogasmonitorapp_pw2.model.BiogasReactor
import ua.kpi.biogasmonitorapp_pw2.model.SampleBiogasData

class BiogasRepository(private val dao: ReactorDao) {

    val allRecordsFlow: Flow<List<ReactorEntity>> = dao.getAllReactorsFlow()

    suspend fun ensureInitialData() {
        if (dao.getCount() == 0) {
            val initialEntities = SampleBiogasData.defaultReactors.map {
                ReactorEntity.fromDomainModel(it)
            }
            dao.insertAll(initialEntities)
        }
    }

    suspend fun saveReactor(reactor: BiogasReactor) {
        dao.insertReactor(ReactorEntity.fromDomainModel(reactor))
    }

    suspend fun deleteReactor(reactorId: String) {
        dao.deleteById(reactorId)
    }

    suspend fun resetToDefaults() {
        dao.clearAll()
        val initialEntities = SampleBiogasData.defaultReactors.map {
            ReactorEntity.fromDomainModel(it)
        }
        dao.insertAll(initialEntities)
    }
}