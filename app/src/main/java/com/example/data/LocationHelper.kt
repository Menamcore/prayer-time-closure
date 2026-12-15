package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

data class DetectedLocation(
  val latitude: Double,
  val longitude: Double,
  val timezoneOffsetHours: Double,
  val localityName: String?,
)

class LocationHelper(private val context: Context) {

  fun deviceTimezoneOffsetHours(): Double {
    val rawOffsetMs = TimeZone.getDefault().getOffset(System.currentTimeMillis())
    return rawOffsetMs / 3_600_000.0
  }

  @SuppressLint("MissingPermission")
  suspend fun fetchCoarseLocation(): DetectedLocation? {
    val client = LocationServices.getFusedLocationProviderClient(context)
    val location: Location? =
      suspendCancellableCoroutine { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        client
          .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
          .addOnSuccessListener { current ->
            if (current != null) {
              cont.resume(current)
            } else {
              client.lastLocation
                .addOnSuccessListener { last -> cont.resume(last) }
                .addOnFailureListener { cont.resume(null) }
            }
          }
          .addOnFailureListener {
            client.lastLocation
              .addOnSuccessListener { last -> cont.resume(last) }
              .addOnFailureListener { cont.resume(null) }
          }
      }

    val resolved = location ?: return null
    val locality = resolveLocalityName(resolved.latitude, resolved.longitude)
    return DetectedLocation(
      latitude = resolved.latitude,
      longitude = resolved.longitude,
      timezoneOffsetHours = deviceTimezoneOffsetHours(),
      localityName = locality,
    )
  }

  @Suppress("DEPRECATION")
  private suspend fun resolveLocalityName(lat: Double, lon: Double): String? =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) return@withContext null
      try {
        val geocoder = Geocoder(context, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          suspendCancellableCoroutine { cont ->
            geocoder.getFromLocation(lat, lon, 1) { addresses ->
              val addr = addresses.firstOrNull()
              cont.resume(addr?.locality ?: addr?.adminArea ?: addr?.countryName)
            }
          }
        } else {
          val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
          addr?.locality ?: addr?.adminArea ?: addr?.countryName
        }
      } catch (_: Exception) {
        null
      }
    }
}
