package com.example.domain.util

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * حساب زاوية اتجاه القبلة (الكعبة المشرفة بمكة المكرمة)
 * خط العرض: 21.4225° N
 * خط الطول: 39.8262° E
 */
object QiblaCalculator {

    private const val KAABA_LAT = 21.4225241
    private const val KAABA_LNG = 39.8261818

    // الافتراضي: إحداثيات الرياض
    const val DEFAULT_RIYADH_LAT = 24.7136
    const val DEFAULT_RIYADH_LNG = 46.6753

    /**
     * حساب زاوية القبلة بالدرجات من الشمال الجغرافي (0° - 360°)
     */
    fun calculateQiblaAngle(userLat: Double = DEFAULT_RIYADH_LAT, userLng: Double = DEFAULT_RIYADH_LNG): Float {
        val lat1 = Math.toRadians(userLat)
        val lat2 = Math.toRadians(KAABA_LAT)
        val deltaLng = Math.toRadians(KAABA_LNG - userLng)

        val y = sin(deltaLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLng)

        var bearing = Math.toDegrees(atan2(y, x))
        bearing = (bearing + 360.0) % 360.0
        return bearing.toFloat()
    }
}
