package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerType {
    FAJR,
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA
}

enum class PrayerCalcMethod(
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutesAfterMaghrib: Int? = null
) {
    EGYPTIAN(19.5, 17.5, null),
    UMM_AL_QURA(18.5, 0.0, 90),
    MWL(18.0, 17.0, null),
    ISNA(15.0, 15.0, null)
}

data class PrayerSlot(
    val type: PrayerType,
    val minutesSinceMidnight: Int,
    val formattedTime: String
)

data class NextPrayerInfo(
    val type: PrayerType,
    val timeFormatted: String,
    val remainingMinutes: Int,
    val allTodayPrayers: List<PrayerSlot>
)

data class DetectedLocationResult(
    val latitude: Double,
    val longitude: Double,
    val cityLabel: String
)

object PrayerTimeCalculator {

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    fun tryGetBestLocation(context: Context): DetectedLocationResult? {
        if (!hasCoarseLocationPermission(context)) return null
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val providers = listOf(
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER,
                LocationManager.GPS_PROVIDER
            )
            var best: Location? = null
            for (provider in providers) {
                val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                if (loc != null && (best == null || loc.time > best.time)) {
                    best = loc
                }
            }
            val found = best ?: return null
            val city = runCatching {
                val geocoder = Geocoder(context, Locale.getDefault())
                val list = geocoder.getFromLocation(found.latitude, found.longitude, 1)
                val addr = list?.firstOrNull()
                addr?.locality ?: addr?.adminArea ?: addr?.countryName
            }.getOrNull().orEmpty()

            DetectedLocationResult(
                latitude = found.latitude,
                longitude = found.longitude,
                cityLabel = city
            )
        } catch (_: Exception) {
            null
        }
    }

    fun resolveCoordinates(
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<Double, Double> {
        if (!latitude.isNaN() && !longitude.isNaN() && latitude in -85.0..85.0 && longitude in -180.0..180.0) {
            return latitude to longitude
        }
        return when (timeZone.id) {
            "Africa/Cairo" -> 30.0444 to 31.2357
            "Asia/Riyadh" -> 24.7136 to 46.6753
            "Asia/Dubai" -> 25.2048 to 55.2708
            "Asia/Kuwait" -> 29.3759 to 47.9774
            "Asia/Qatar" -> 25.2854 to 51.5310
            "Asia/Amman" -> 31.9454 to 35.9284
            "Asia/Beirut" -> 33.8938 to 35.5018
            "Asia/Baghdad" -> 33.3152 to 44.3661
            "Africa/Casablanca" -> 33.5731 to -7.5898
            "Africa/Tunis" -> 36.8065 to 10.1815
            "Africa/Algiers" -> 36.7538 to 3.0588
            "Europe/Istanbul", "Asia/Istanbul" -> 41.0082 to 28.9784
            else -> {
                val offsetHours = timeZone.getOffset(System.currentTimeMillis()) / 3_600_000.0
                val fallbackLat = if (offsetHours in 1.0..5.0) 27.0 else 30.0
                val fallbackLng = (offsetHours * 15.0).coerceIn(-180.0, 180.0)
                fallbackLat to fallbackLng
            }
        }
    }

    fun inferCityLabel(
        savedLabel: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        if (savedLabel.isNotBlank()) return savedLabel
        val zonePart = timeZone.id.substringAfter('/', timeZone.id).replace('_', ' ')
        return zonePart.ifBlank { "Local" }
    }

    fun findNextPrayer(
        now: Calendar,
        latitude: Double,
        longitude: Double,
        methodIndex: Int,
        is24Hour: Boolean
    ): NextPrayerInfo {
        val (lat, lng) = resolveCoordinates(latitude, longitude, now.timeZone)
        val todaySlots = computeDailyPrayers(now, lat, lng, methodIndex, is24Hour)
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val upcomingToday = todaySlots.firstOrNull { it.minutesSinceMidnight > nowMinutes }
        if (upcomingToday != null) {
            return NextPrayerInfo(
                type = upcomingToday.type,
                timeFormatted = upcomingToday.formattedTime,
                remainingMinutes = (upcomingToday.minutesSinceMidnight - nowMinutes).coerceAtLeast(1),
                allTodayPrayers = todaySlots
            )
        }

        // After Isha -> compute tomorrow's Fajr
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowSlots = computeDailyPrayers(tomorrow, lat, lng, methodIndex, is24Hour)
        val fajrTomorrow = tomorrowSlots.first()
        val remaining = (24 * 60 - nowMinutes) + fajrTomorrow.minutesSinceMidnight
        return NextPrayerInfo(
            type = fajrTomorrow.type,
            timeFormatted = fajrTomorrow.formattedTime,
            remainingMinutes = remaining.coerceAtLeast(1),
            allTodayPrayers = todaySlots
        )
    }

    fun computeDailyPrayers(
        date: Calendar,
        latitude: Double,
        longitude: Double,
        methodIndex: Int,
        is24Hour: Boolean
    ): List<PrayerSlot> {
        val method = PrayerCalcMethod.entries.getOrElse(methodIndex) { PrayerCalcMethod.EGYPTIAN }
        val year = date.get(Calendar.YEAR)
        val month = date.get(Calendar.MONTH) + 1
        val day = date.get(Calendar.DAY_OF_MONTH)
        val tzHours = date.timeZone.getOffset(date.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / 360.0
        val (decl, eqT) = sunPosition(jd)

        val noonHours = 12.0 + tzHours - longitude / 15.0 - eqT
        val fajrHours = noonHours - sunAngleTime(method.fajrAngle, latitude, decl)
        val maghribHours = noonHours + sunAngleTime(0.833, latitude, decl)
        val asrHours = noonHours + asrAngleTime(1.0, latitude, decl)
        val ishaHours = if (method.ishaFixedMinutesAfterMaghrib != null) {
            maghribHours + (method.ishaFixedMinutesAfterMaghrib / 60.0)
        } else {
            noonHours + sunAngleTime(method.ishaAngle, latitude, decl)
        }

        val dhuhrMinutes = toMinutes(noonHours + (1.0 / 60.0)) // +1 min safety after zenith
        val rawSlots = listOf(
            PrayerType.FAJR to toMinutes(fajrHours),
            PrayerType.DHUHR to dhuhrMinutes,
            PrayerType.ASR to toMinutes(asrHours),
            PrayerType.MAGHRIB to toMinutes(maghribHours),
            PrayerType.ISHA to toMinutes(ishaHours)
        )

        return rawSlots.map { (type, mins) ->
            PrayerSlot(
                type = type,
                minutesSinceMidnight = mins,
                formattedTime = formatMinutes(mins, is24Hour)
            )
        }
    }

    private fun toMinutes(hours: Double): Int {
        val normalized = ((hours % 24.0) + 24.0) % 24.0
        return (normalized * 60.0).roundToInt().coerceIn(0, 24 * 60 - 1)
    }

    private fun formatMinutes(totalMins: Int, is24Hour: Boolean): String {
        val h24 = (totalMins / 60) % 24
        val m = totalMins % 60
        if (is24Hour) {
            return String.format(Locale.US, "%02d:%02d", h24, m)
        }
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d", h12, m)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqT = q / 15.0 - fixHour(ra)
        return decl to eqT
    }

    private fun sunAngleTime(angleDeg: Double, latDeg: Double, declDeg: Double): Double {
        val cosH = (-sinDeg(angleDeg) - sinDeg(latDeg) * sinDeg(declDeg)) /
            (cosDeg(latDeg) * cosDeg(declDeg))
        val clamped = cosH.coerceIn(-0.999, 0.999)
        return acosDeg(clamped) / 15.0
    }

    private fun asrAngleTime(shadowFactor: Double, latDeg: Double, declDeg: Double): Double {
        val absLatMinusDecl = kotlin.math.abs(latDeg - declDeg)
        val cotAngle = shadowFactor + tan(Math.toRadians(absLatMinusDecl))
        val angleDeg = Math.toDegrees(atan2(1.0, cotAngle))
        val cosH = (sinDeg(angleDeg) - sinDeg(latDeg) * sinDeg(declDeg)) /
            (cosDeg(latDeg) * cosDeg(declDeg))
        val clamped = cosH.coerceIn(-0.999, 0.999)
        return acosDeg(clamped) / 15.0
    }

    private fun fixAngle(a: Double): Double {
        var r = a % 360.0
        if (r < 0.0) r += 360.0
        return r
    }

    private fun fixHour(a: Double): Double {
        var r = a % 24.0
        if (r < 0.0) r += 24.0
        return r
    }

    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
