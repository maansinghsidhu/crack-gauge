package com.northfield.crackgauge.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.crackGaugeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "crack_gauge_prefs",
)

data class AppPreferences(
    val useDynamicColor: Boolean = false,
    val preferMetricUnits: Boolean = true,
    val activePropertyId: String = DEFAULT_PROPERTY_ID,
    val debugProPreview: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val lastSyncMessage: String = "Not synced yet",
) {
    companion object {
        const val DEFAULT_PROPERTY_ID = "default-walkthrough"
    }
}

class AppPreferencesRepository(
    private val context: Context,
) {
    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val PREFER_METRIC_UNITS = booleanPreferencesKey("prefer_metric_units")
        val ACTIVE_PROPERTY_ID = stringPreferencesKey("active_property_id")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_SYNCED_EPOCH_MS = longPreferencesKey("last_synced_epoch_ms")
        val LAST_SYNC_MESSAGE = stringPreferencesKey("last_sync_message")
    }

    val preferencesFlow: Flow<AppPreferences> = context.crackGaugeDataStore.data
        .map { prefs ->
            AppPreferences(
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                preferMetricUnits = prefs[Keys.PREFER_METRIC_UNITS] ?: true,
                activePropertyId = prefs[Keys.ACTIVE_PROPERTY_ID] ?: AppPreferences.DEFAULT_PROPERTY_ID,
                debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                lastSyncedEpochMs = prefs[Keys.LAST_SYNCED_EPOCH_MS] ?: 0L,
                lastSyncMessage = prefs[Keys.LAST_SYNC_MESSAGE] ?: "Not synced yet",
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): AppPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.crackGaugeDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setPreferMetricUnits(metric: Boolean) {
        withContext(Dispatchers.IO) {
            context.crackGaugeDataStore.edit { it[Keys.PREFER_METRIC_UNITS] = metric }
        }
    }

    suspend fun setActivePropertyId(propertyId: String) {
        withContext(Dispatchers.IO) {
            context.crackGaugeDataStore.edit { it[Keys.ACTIVE_PROPERTY_ID] = propertyId }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.crackGaugeDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun updateCloudSyncStatus(epochMs: Long, message: String) {
        withContext(Dispatchers.IO) {
            context.crackGaugeDataStore.edit { prefs ->
                prefs[Keys.LAST_SYNCED_EPOCH_MS] = epochMs
                prefs[Keys.LAST_SYNC_MESSAGE] = message
            }
        }
    }
}
