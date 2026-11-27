// Implementación de SettingsRepository para persistir preferencias y horarios de atención.
package com.example.turnofacil.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.example.turnofacil.data.repository.SettingsRepository
import com.example.turnofacil.domain.model.BusinessHours
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalTime

class SettingsRepositoryImpl(
    private val context: Context
) : SettingsRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("turnofacil_settings", Context.MODE_PRIVATE)

    private val languageFlow = MutableStateFlow(getLanguageInternal())
    private val hoursFlow = MutableStateFlow(getHoursInternal())
    private val lastSyncFlow = MutableStateFlow(getLastSyncInternal())

    private fun getLanguageInternal(): String =
        prefs.getString("language", "es") ?: "es"

    private fun getHoursInternal(): BusinessHours {
        val open = prefs.getString("open_time", "09:00") ?: "09:00"
        val close = prefs.getString("close_time", "18:00") ?: "18:00"
        val slot = prefs.getInt("slot_minutes", 30)
        return BusinessHours(
            open = try { LocalTime.parse(open) } catch (e: Exception) { LocalTime.of(9, 0) },
            close = try { LocalTime.parse(close) } catch (e: Exception) { LocalTime.of(18, 0) },
            slotMinutes = slot
        )
    }

    private fun getLastSyncInternal(): Long? {
        val valMs = prefs.getLong("last_sync", -1L)
        return if (valMs == -1L) null else valMs
    }

    override fun observeLanguage(): Flow<String> = languageFlow

    override fun observeHours(): Flow<BusinessHours> = hoursFlow

    override fun observeLastSync(): Flow<Long?> = lastSyncFlow

    override suspend fun setLanguage(code: String) {
        prefs.edit().putString("language", code).apply()
        languageFlow.value = code
        PreferenciasApp.establecerIdioma(context, code)
    }

    override suspend fun setHours(hours: BusinessHours) {
        prefs.edit()
            .putString("open_time", hours.open.toString())
            .putString("close_time", hours.close.toString())
            .putInt("slot_minutes", hours.slotMinutes)
            .apply()
        hoursFlow.value = hours
    }

    override suspend fun setLastSync(epochMs: Long) {
        prefs.edit().putLong("last_sync", epochMs).apply()
        lastSyncFlow.value = epochMs
    }
}
