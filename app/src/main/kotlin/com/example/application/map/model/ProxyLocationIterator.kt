package com.example.application.map.model

import android.annotation.SuppressLint
import com.tomtom.sdk.annotations.InternalTomTomSdkApi
import com.tomtom.sdk.common.functional.Either
import com.tomtom.sdk.location.BetaExtendedLocationApi
import com.tomtom.sdk.location.GeoLocation
import com.tomtom.sdk.location.Location
import com.tomtom.sdk.location.simulation.SimulationStrategy
import kotlin.time.Duration

@OptIn(BetaExtendedLocationApi::class, InternalTomTomSdkApi::class)
@SuppressLint("RestrictedApi")
internal class ProxyLocationIterator private constructor(
    private val simulationStrategy: SimulationStrategy? = null,
    private val locationIterator: Iterator<SimulatedPosition<Location>>? = null,
) : Iterator<SimulatedPosition<Either<GeoLocation, Location>>> {
    override fun hasNext(): Boolean = simulationStrategy?.hasNext() ?: locationIterator?.hasNext() ?: false

    override fun next(): SimulatedPosition<Either<GeoLocation, Location>> {
        if (!hasNext()) throw NoSuchElementException()

        return when {
            simulationStrategy != null -> {
                val simulationLocation = simulationStrategy.calculateLocation()
                SimulatedPosition(Either.left(simulationLocation.location), simulationLocation.delay)
            }

            locationIterator != null -> {
                val simulatedLocation = locationIterator.next()
                SimulatedPosition(Either.right(simulatedLocation.location), simulatedLocation.delay)
            }

            else -> throw IllegalStateException("Invalid configuration.")
        }
    }

    companion object {
        fun create(simulationStrategy: SimulationStrategy) =
            ProxyLocationIterator(simulationStrategy = simulationStrategy)

        fun create(locationIterator: Iterator<SimulatedPosition<Location>>) =
            ProxyLocationIterator(locationIterator = locationIterator)
    }
}

internal data class SimulatedPosition<T>(
    val location: T,
    val delay: Duration = Duration.ZERO,
)
