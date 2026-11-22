package com.example.benito_tia.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.benito_tia.data.entity.ReportEntity

@Dao
interface ReportDao {


    @Insert
    suspend fun insertReport(report: ReportEntity)

    // Mengambil seluruh laporan
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    suspend fun getAllReports(): List<ReportEntity>

    // Mengambil laporan berdasarkan ID
    @Query("SELECT * FROM reports WHERE id = :reportId")
    suspend fun getReportById(reportId: Int): ReportEntity?


    @Update
    suspend fun updateReport(report: ReportEntity)


    @Query("DELETE FROM reports WHERE id = :reportId")
    suspend fun deleteReportById(reportId: Int)


}