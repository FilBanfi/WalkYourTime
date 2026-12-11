package com.filbanfi.walkyourtime

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Gestore dedicato per l'integrazione con Google Health Connect.
 * Permette di leggere i passi sincronizzati da smartwatch, smartband e app companion esterne.
 */
class HealthConnectManager(private val context: Context) {

    private val healthConnectClient by lazy {
        if (isHealthConnectAvailable()) HealthConnectClient.getOrCreate(context) else null
    }

    val requiredPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class)
    )

    /**
     * Verifica se Health Connect è disponibile sul dispositivo.
     */
    fun isHealthConnectAvailable(): Boolean {
        val status = HealthConnectClient.getSdkStatus(context)
        return status == HealthConnectClient.SDK_AVAILABLE
    }

    /**
     * Controlla se l'app Health Connect necessita installazione/aggiornamento.
     */
    fun isHealthConnectNotInstalled(): Boolean {
        val status = HealthConnectClient.getSdkStatus(context)
        return status == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED ||
               status == HealthConnectClient.SDK_UNAVAILABLE
    }

    /**
     * Controlla se i permessi necessari sono già stati concessi.
     */
    suspend fun hasAllPermissions(): Boolean {
        val client = healthConnectClient ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return granted.containsAll(requiredPermissions)
    }

    /**
     * Legge i passi totali registrati in Health Connect per la giornata di oggi.
     */
    suspend fun readTodaySteps(): Int {
        val client = healthConnectClient ?: return 0
        return try {
            val zoneId = ZoneId.systemDefault()
            val startOfDay = LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant()
            val now = Instant.now()

            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = StepsRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startOfDay, now)
                )
            )
            response.records.sumOf { it.count.toInt() }
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    companion object {
        const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"

        fun getPlayStoreIntent(): Intent {
            return Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/apps/details?id=$HEALTH_CONNECT_PACKAGE")
            }
        }
    }
}
