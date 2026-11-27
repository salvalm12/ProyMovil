// Contrato para gestionar la configuración local de idioma y horarios.
package com.example.turnofacil.data.repository

import com.example.turnofacil.domain.model.BusinessHours
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeLanguage(): Flow<String>            // es o en
    fun observeHours(): Flow<BusinessHours>
    fun observeLastSync(): Flow<Long?>
    fun observeAutoSync(): Flow<Boolean>
    suspend fun setLanguage(code: String)
    suspend fun setHours(hours: BusinessHours)
    suspend fun setLastSync(epochMs: Long)
    suspend fun setAutoSync(enabled: Boolean)
}
