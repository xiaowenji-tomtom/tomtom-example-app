package com.example.application.map.model

import android.annotation.SuppressLint
import com.tomtom.sdk.annotations.ExternalScope
import com.tomtom.sdk.annotations.InternalTomTomSdkApi
import com.tomtom.sdk.annotations.RestrictToExtendedFlavor
import com.tomtom.sdk.common.SystemClock
import com.tomtom.sdk.common.collections.addOrThrow
import com.tomtom.sdk.common.functional.Either
import com.tomtom.sdk.common.functional.ifLeft
import com.tomtom.sdk.common.functional.ifRight
import com.tomtom.sdk.location.BetaExtendedLocationApi
import com.tomtom.sdk.location.GeoLocation
import com.tomtom.sdk.location.Location
import com.tomtom.sdk.location.LocationProvider
import com.tomtom.sdk.location.OnLocationUpdateListener
import com.tomtom.sdk.location.copy
import com.tomtom.sdk.location.geoLocation
import com.tomtom.sdk.location.simulation.OnSimulationCompleteListener
import com.tomtom.sdk.location.simulation.SimulationStrategy
import com.tomtom.sdk.location.time.Time
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.TimeUnit

/**
 * An implementation of [LocationProvider] that simulates location updates for testing purposes.
 * Allows the specification of a strategy that determines how locations will be returned.
 *
 * If [SimulationLocationProvider] is used in [com.tomtom.sdk.navigation.TomTomNavigation], make sure that it is used
 * in [com.tomtom.sdk.map.display.TomTomMap] instead of [com.tomtom.sdk.location.mapmatched.MapMatchedLocationProvider].
 *
 * @property strategy An instance of [SimulationStrategy] that simulates the location updates.
 */
@OptIn(BetaExtendedLocationApi::class, InternalTomTomSdkApi::class)
@SuppressLint("RestrictedApi")
class SimulationLocationProvider2 internal constructor(
    val strategy: SimulationStrategy,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
    dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val adjustToCurrentTime: Boolean = false,
    private val onSimulationCompleteListener: OnSimulationCompleteListener? = null,
) : LocationProvider {
    private val coroutineScope: CoroutineScope =
        CoroutineScope(dispatcher + CoroutineName("SimulationLocationProvider"))
    private var simulationJob: Job? = null

    private val onLocationUpdateListeners = CopyOnWriteArraySet<OnLocationUpdateListener>()

    private var closed = false
    private var running = false
    private var currentLocation: GeoLocation? = null
    private var locationIterator: ProxyLocationIterator = ProxyLocationIterator.create(strategy)

    internal constructor(
        strategy: SimulationStrategy,
        locationIterator: ProxyLocationIterator,
        backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
        dispatcher: CoroutineDispatcher = Dispatchers.Main,
        adjustToCurrentTime: Boolean = false,
        onSimulationCompleteListener: OnSimulationCompleteListener? = null,
    ) : this(
        strategy = strategy,
        backgroundDispatcher = backgroundDispatcher,
        dispatcher = dispatcher,
        adjustToCurrentTime = adjustToCurrentTime,
        onSimulationCompleteListener = onSimulationCompleteListener,
    ) {
        this.locationIterator = locationIterator
    }

    /**
     * The last known location, or null if no location has been determined yet.
     */
    override val lastKnownLocation: GeoLocation?
        get() {
            checkNotClosed()
            return currentLocation
        }

    var lastTime = 0L

    /**
     * Starts location updates.
     */
    override fun enable() {
        checkNotClosed()
        if (running) {
            return
        }
        running = true

        simulationJob =
            coroutineScope.launch {
                while (locationIterator.hasNext() && isActive) {
                    val simulationLocation = withContext(backgroundDispatcher) { locationIterator.next() }
                    notifyLocation(simulationLocation)
                    delay(1000)
                }
                notifyComplete()
            }
    }

    /**
     * Stops location updates.
     */
    override fun disable() {
        checkNotClosed()
        running = false
        simulationJob?.cancel()
    }

    /**
     * Cancels the unfinished work and removes all registered [OnLocationUpdateListener]s.
     */
    override fun close() {
        if (closed) return
        coroutineScope.cancel()
        onLocationUpdateListeners.clear()
        closed = true
    }

    /**
     * Adds an [OnLocationUpdateListener] which informs about new [GeoLocation] each time a location change occurs.
     * Location updates will be delivered on the main (UI) thread.
     *
     * @param listener The [OnLocationUpdateListener] to add.
     * @throws IllegalArgumentException if listener is already added.
     */
    override fun addOnLocationUpdateListener(listener: OnLocationUpdateListener) {
        checkNotClosed()
        onLocationUpdateListeners.addOrThrow(listener)
    }

    /**
     * Removes previously registered [OnLocationUpdateListener].
     *
     * @param listener The [OnLocationUpdateListener] to remove.
     */
    override fun removeOnLocationUpdateListener(listener: OnLocationUpdateListener) {
        checkNotClosed()
        onLocationUpdateListeners.remove(listener)
    }

    private fun notifyLocation(simulatedPosition: SimulatedPosition<Either<GeoLocation, Location>>) {
        simulatedPosition.location
            .ifLeft { geoLocation ->
                notifyLocation(
                    geoLocation.run {
                        if (adjustToCurrentTime) {
                            GeoLocation(
                                position = this.position,
                                accuracy = this.accuracy,
                                course = this.course,
                                speed = this.speed,
                                altitude = this.altitude,
                                time = System.currentTimeMillis(),
                                elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos(),
                                provider = this.provider,
                                providerType = this.providerType,
                                extras = this.extras,
                            )
                        } else {
                            this
                        }
                    },
                )
            }
            .ifRight { location ->
                notifyLocation(
                    location.run {
                        if (adjustToCurrentTime) {
                            copy(
                                time = Time(
                                    utcMilliseconds = System.currentTimeMillis(),
                                    monotonicNanoseconds = SystemClock.elapsedRealtimeNanos(),
                                ),
                            )
                        } else {
                            this
                        }
                    },
                )
            }
    }

    private fun notifyLocation(location: GeoLocation) {
        currentLocation = location
        onLocationUpdateListeners.forEach { it.onLocationUpdate(location) }
    }

    private fun notifyLocation(location: Location) {
        currentLocation = location.geoLocation
        onLocationUpdateListeners.forEach { it.onLocationUpdate(location) }
    }

    private fun notifyComplete() {
        onSimulationCompleteListener?.onSimulationComplete()
    }

    private fun checkNotClosed() = check(!closed) { "Instance has been closed." }

    @RestrictToExtendedFlavor(ExternalScope.LIBRARY_GROUP)
    companion object {
        /**
         * Create a new instance of [LocationProvider].
         *
         * @param strategy            Simulation strategy to use.
         * @param adjustToCurrentTime Whether to use the current time (true), or
         *                            whether to use the timestamps provided by the strategy (false)
         *                            when issuing the location notification.
         */
        @JvmStatic
        fun create(
            strategy: SimulationStrategy,
            adjustToCurrentTime: Boolean = false,
        ): LocationProvider = SimulationLocationProvider2(
            strategy = strategy,
            adjustToCurrentTime = adjustToCurrentTime,
        )
    }
}
