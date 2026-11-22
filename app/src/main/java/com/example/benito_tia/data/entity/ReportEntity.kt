package com.example.benito_tia.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val category: String,
    val description: String,
    val location: String,
    val status: String = "Menunggu",

    val createdAt: Long = System.currentTimeMillis()
)