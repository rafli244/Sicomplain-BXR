package com.example.benito_tia.data.model

data class ReportResponse(
    val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val location: String,
    val status: String,
    val created_at: String
)