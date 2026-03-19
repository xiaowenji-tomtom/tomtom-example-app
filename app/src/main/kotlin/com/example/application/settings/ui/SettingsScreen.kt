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

package com.example.application.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.application.settings.data.SettingsRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit,
    onRestartApp: () -> Unit,
    viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory,
        extras = MutableCreationExtras().apply {
            set(SettingsViewModel.SETTINGS_REPOSITORY, settingsRepository)
            set(SettingsViewModel.ON_RESTART_APP, onRestartApp)
        },
    ),
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(
        rememberTopAppBarState(),
    )
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            SettingsPageHeader(
                title = stringResource(id = R.string.settings_title),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        val settingsUiState by viewModel.settingsUiState.collectAsState()

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(color = MaterialTheme.colorScheme.background),
        ) {
            if (settingsUiState is SettingsUiState.Enabled) {
                SettingsList(
                    settingsUiState = settingsUiState as SettingsUiState.Enabled,
                    onTelemetryConsentLevelChange = viewModel::updateTelemetryConsentLevel,
                    onDensityKChange = viewModel::updateDensityK,
                    onLookaheadMultiplierChange = viewModel::updateLookaheadMultiplier,
                    onBufferFactorChange = viewModel::updateBufferFactor,
                    onMinTriggerMChange = viewModel::updateMinTriggerM,
                    onMaxTriggerMChange = viewModel::updateMaxTriggerM,
                    onBoundaryGuardMChange = viewModel::updateBoundaryGuardM,
                    onDefaultTriggerMChange = viewModel::updateDefaultTriggerM,
                    onNearestStationMinChange = viewModel::updateNearestStationMin,
                )
            }
        }
    }
}

@Composable
private fun SettingsList(
    settingsUiState: SettingsUiState.Enabled,
    onTelemetryConsentLevelChange: (Int) -> Unit,
    onDensityKChange: (Int) -> Unit,
    onLookaheadMultiplierChange: (Double) -> Unit,
    onBufferFactorChange: (Double) -> Unit,
    onMinTriggerMChange: (Double) -> Unit,
    onMaxTriggerMChange: (Double) -> Unit,
    onBoundaryGuardMChange: (Double) -> Unit,
    onDefaultTriggerMChange: (Double) -> Unit,
    onNearestStationMinChange: (Double) -> Unit,
) {
    TelemetryConsentLevelSelector(
        selectedIndex = settingsUiState.telemetryConsentLevel,
        onValueChange = onTelemetryConsentLevelChange,
    )

    SectionHeader(title = stringResource(R.string.settings_section_algorithm))

    NumericSettingUI(
        title = stringResource(R.string.settings_label_density_k),
        value = settingsUiState.densityK.toString(),
        onValueChange = { it.toIntOrNull()?.let(onDensityKChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_buffer_exponent),
        value = settingsUiState.lookaheadMultiplier.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onLookaheadMultiplierChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_buffer_coeff),
        value = settingsUiState.bufferFactor.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onBufferFactorChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_min_trigger_m),
        value = settingsUiState.minTriggerM.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onMinTriggerMChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_max_trigger_m),
        value = settingsUiState.maxTriggerM.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onMaxTriggerMChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_boundary_guard_m),
        value = settingsUiState.boundaryGuardM.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onBoundaryGuardMChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_default_trigger_m),
        value = settingsUiState.defaultTriggerM.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onDefaultTriggerMChange) }
    )

    NumericSettingUI(
        title = stringResource(R.string.settings_label_nearest_station_min),
        value = settingsUiState.nearestStationMin.toString(),
        onValueChange = { it.toDoubleOrNull()?.let(onNearestStationMinChange) }
    )
}
