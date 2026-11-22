package com.example.benito_tia

data class Report(
    val title: String,
    val category: String,
    val date: String,
    val status: String,
    val id: Int = 0
)