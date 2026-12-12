package com.example.benito_tia

import io.github.jan.supabase.postgrest.from

suspend fun testSupabaseConnection() {
    val response = SupabaseClient.client
        .from("reports")
        .select()

    println("Supabase berhasil terhubung!")
}