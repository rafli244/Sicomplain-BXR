package com.example.benito_tia.data.remote

import com.example.benito_tia.data.model.ReportResponse
import com.example.benito_tia.data.model.ReportRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface ReportApiService {

    // Mengambil seluruh laporan
    @GET("reports")
    suspend fun getReports(): Response<List<ReportResponse>>

    // Menambahkan laporan
    @POST("reports")
    suspend fun createReport(
        @Body report: ReportRequest
    ): Response<List<ReportResponse>>

    // Memperbarui laporan
    @PATCH("reports")
    suspend fun updateReport(
        @Query("id") id: String,
        @Body report: ReportRequest
    ): Response<List<ReportResponse>>

    // Menghapus laporan
    @DELETE("reports")
    suspend fun deleteReport(
        @Query("id") id: String
    ): Response<Unit>
}