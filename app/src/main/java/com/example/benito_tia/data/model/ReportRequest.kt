
package com.example.benito_tia.data.model

import com.google.gson.annotations.SerializedName

data class ReportRequest(
    val title: String,
    val category: String,
    val description: String,
    val location: String,
    val status: String = "Menunggu"
)