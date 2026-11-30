package com.example.benito_tia

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {

    val client = createSupabaseClient(
        supabaseUrl = "https://ovwbgjhlkpkkwmgfiofq.supabase.co",
        supabaseKey = "sb_publishable_iXH-07gHmfOWJ2Eb3uEHXw_UF8NNr8W"
    ) {
        install(Postgrest)
    }
}