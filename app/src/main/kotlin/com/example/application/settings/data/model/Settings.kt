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

package com.example.application.settings.data.model

data class Settings(
    val telemetryConsentLevel: Int?,
    val densityK: Int = 5,
    val bufferExponent: Double = 0.7,
    val bufferCoeff: Double = 2.6,
    val minTriggerM: Double = 2_000.0,
    val maxTriggerM: Double = 15_000.0,
    val boundaryGuardM: Double = 15_000.0,
    val defaultTriggerM: Double = 3_000.0,
    val nearestStationMin: Double = 0.0,
)
