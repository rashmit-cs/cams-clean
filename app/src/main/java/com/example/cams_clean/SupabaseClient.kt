package com.example.cams_clean

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage

object SupabaseClient {

    private const val SUPABASE_URL = "https://fzhuwoihxvuqxvzxkofj.supabase.co"

    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZ6aHV3b2loeHZ1cXh2enhrb2ZqIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzQwNjk5MTgsImV4cCI6MjA4OTY0NTkxOH0.bVKrIRDIFBQ8C_Xl-D0J6JH9qX1pBGioDDFSTs4_lqk" // keep same

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Storage)
    }
}