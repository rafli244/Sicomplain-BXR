
package com.example.benito_tia

import android.util.Log
import com.example.benito_tia.data.model.ReportRequest
import com.example.benito_tia.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object NetworkTest {

    suspend fun testNetworkConnection() {
        withContext(Dispatchers.IO) {

            var connection: HttpURLConnection? = null

            try {
                val url = URL(
                    "https://ovwbgjhlkpkkwmgfiofq.supabase.co/rest/v1/reports?select=*"
                )

                connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                connection.setRequestProperty(
                    "apikey",
                    "sb_publishable_iXH-07gHmfOWJ2Eb3uEHXw_UF8NNr8W"
                )

                connection.setRequestProperty(
                    "Authorization",
                    "Bearer sb_publishable_iXH-07gHmfOWJ2Eb3uEHXw_UF8NNr8W"
                )

                val responseCode = connection.responseCode

                val responseMessage = if (responseCode >= 400) {
                    connection.errorStream?.bufferedReader()?.use {
                        it.readText()
                    }
                } else {
                    connection.inputStream.bufferedReader().use {
                        it.readText()
                    }
                }

                Log.d("NETWORK_TEST", "HTTP Status: $responseCode")
                Log.d("NETWORK_TEST", "Response: $responseMessage")

            } catch (e: Exception) {
                Log.e("NETWORK_TEST", "Koneksi gagal", e)

            } finally {
                connection?.disconnect()
            }
        }
    }
    suspend fun testPatchReport() {
        try {
            // Data laporan yang akan diperbarui
            val updatedReport = ReportRequest(
                title = "Jalan Rusak",
                category = "Jalan Rusak",
                description = "Pengujian PATCH berhasil",
                location = "Belum ditentukan",
                status = "Menunggu"
            )

            // Mengirim request PATCH ke Supabase
            val response = RetrofitClient.api.updateReport(
                id = "eq.1",
                report = updatedReport
            )

            if (response.isSuccessful) {
                Log.d(
                    "SUPABASE_PATCH",
                    "Berhasil memperbarui laporan: ${response.body()}"
                )
            } else {
                val errorMessage = response.errorBody()?.string()

                Log.e(
                    "SUPABASE_PATCH",
                    "HTTP ${response.code()}: $errorMessage"
                )
            }

        } catch (e: Exception) {
            Log.e(
                "SUPABASE_PATCH",
                "Gagal memperbarui laporan",
                e
            )
        }
    }
}
