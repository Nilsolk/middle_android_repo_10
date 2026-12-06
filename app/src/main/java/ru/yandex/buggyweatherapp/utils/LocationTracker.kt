package ru.yandex.buggyweatherapp.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Retrieves the device's location. */
internal class LocationTracker(context: Context) {
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)

    /** Returns the device's current location. */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? = suspendCancellableCoroutine { continuation ->
        val cancellation = CancellationTokenSource()
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(30_000L)
            .setDurationMillis(15_000L)
            .build()

        continuation.invokeOnCancellation { cancellation.cancel() }
        fusedLocationClient.getCurrentLocation(request, cancellation.token)
            .addOnCompleteListener { task ->
                when {
                    task.isCanceled -> continuation.cancel()
                    task.isSuccessful -> continuation.resume(task.result)
                    else -> continuation.resumeWithException(
                        task.exception ?: IllegalStateException("Location request failed")
                    )
                }
            }
    }
}
