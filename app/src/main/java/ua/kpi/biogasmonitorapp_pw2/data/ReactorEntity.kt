package ua.kpi.biogasmonitorapp_pw2.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import ua.kpi.biogasmonitorapp_pw2.model.BiogasReactor

@Entity(tableName = "biogas_reactors")
data class ReactorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val temperature: Double,
    val substrateVolume: Double,
    val methaneShare: Double,
    val operatorEmail: String,
    val recordedAt: Long = System.currentTimeMillis()
) {
    fun toDomainModel(): BiogasReactor = BiogasReactor(
        id = id,
        name = name,
        temperature = temperature,
        substrateVolume = substrateVolume,
        methaneShare = methaneShare,
        operatorEmail = operatorEmail
    )

    companion object {
        fun fromDomainModel(reactor: BiogasReactor): ReactorEntity = ReactorEntity(
            id = reactor.id,
            name = reactor.name,
            temperature = reactor.temperature,
            substrateVolume = reactor.substrateVolume,
            methaneShare = reactor.methaneShare,
            operatorEmail = reactor.operatorEmail
        )
    }
}