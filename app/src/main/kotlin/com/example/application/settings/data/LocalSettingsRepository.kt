/*
Copyright 2026 TomTom International BV.

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
*/

package com.example.application.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.application.settings.data.model.Settings
import kotlinx.coroutines.flow.map

class LocalSettingsRepository(private val localDataSource: DataStore<Preferences>) :
    SettingsRepository {
    override val settings = localDataSource.data.map { preferences ->
        Settings(
            telemetryConsentLevel = preferences[TELEMETRY_CONSENT_LEVEL_KEY],
            densityK = preferences[DENSITY_K_KEY] ?: 5,
            bufferExponent = preferences[BUFFER_EXPONENT_KEY] ?: 0.7,
            bufferCoeff = preferences[BUFFER_COEFF_KEY] ?: 2.6,
            minTriggerM = preferences[MIN_TRIGGER_M_KEY] ?: 2_000.0,
            maxTriggerM = preferences[MAX_TRIGGER_M_KEY] ?: 15_000.0,
            boundaryGuardM = preferences[BOUNDARY_GUARD_M_KEY] ?: 15_000.0,
            defaultTriggerM = preferences[DEFAULT_TRIGGER_M_KEY] ?: 3_000.0,
            nearestStationMin = preferences[NEAREST_STATION_MIN_KEY] ?: 600.0,
        )
    }

    override suspend fun updateTelemetryConsentLevel(value: Int) {
        localDataSource.edit { preferences ->
            preferences[TELEMETRY_CONSENT_LEVEL_KEY] = value
        }
    }

    override suspend fun updateDensityK(value: Int) {
        localDataSource.edit { preferences ->
            preferences[DENSITY_K_KEY] = value
        }
    }

    override suspend fun updateBufferExponent(value: Double) {
        localDataSource.edit { preferences ->
            preferences[BUFFER_EXPONENT_KEY] = value
        }
    }

    override suspend fun updateBufferCoeff(value: Double) {
        localDataSource.edit { preferences ->
            preferences[BUFFER_COEFF_KEY] = value
        }
    }

    override suspend fun updateMinTriggerM(value: Double) {
        localDataSource.edit { preferences ->
            preferences[MIN_TRIGGER_M_KEY] = value
        }
    }

    override suspend fun updateMaxTriggerM(value: Double) {
        localDataSource.edit { preferences ->
            preferences[MAX_TRIGGER_M_KEY] = value
        }
    }

    override suspend fun updateBoundaryGuardM(value: Double) {
        localDataSource.edit { preferences ->
            preferences[BOUNDARY_GUARD_M_KEY] = value
        }
    }

    override suspend fun updateDefaultTriggerM(value: Double) {
        localDataSource.edit { preferences ->
            preferences[DEFAULT_TRIGGER_M_KEY] = value
        }
    }

    override suspend fun updateNearestStationMin(value: Double) {
        localDataSource.edit { preferences ->
            preferences[NEAREST_STATION_MIN_KEY] = value
        }
    }

    private companion object {
        val TELEMETRY_CONSENT_LEVEL_KEY = intPreferencesKey("telemetry_consent_level")
        val DENSITY_K_KEY = intPreferencesKey("density_k")
        val BUFFER_EXPONENT_KEY = doublePreferencesKey("lookahead_multiplier")
        val BUFFER_COEFF_KEY = doublePreferencesKey("buffer_factor")
        val MIN_TRIGGER_M_KEY = doublePreferencesKey("min_trigger_m")
        val MAX_TRIGGER_M_KEY = doublePreferencesKey("max_trigger_m")
        val BOUNDARY_GUARD_M_KEY = doublePreferencesKey("boundary_guard_m")
        val DEFAULT_TRIGGER_M_KEY = doublePreferencesKey("default_trigger_m")
        val NEAREST_STATION_MIN_KEY = doublePreferencesKey("nearest_station_min")
    }
}
