package com.example.application.horizon.element

import com.example.application.common.formatDistance
import com.tomtom.quantity.Distance
import com.tomtom.sdk.navigation.horizon.elements.poi.PoiElement2

data class Poi(
    val id: String?,
    val name: String,
    val distance: Distance?,
    val element: PoiElement2
) {
    val formattedDistance: String
        get() {
            return formatDistance(distance ?: Distance.ZERO)
        }

    override fun toString(): String {
        return "{$name $distance}"
    }
}
