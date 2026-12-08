package com.example.ternakku

import android.app.Application
import com.example.ternakku.data.TokenManager
import com.example.ternakku.network.RetrofitClient
import com.example.ternakku.repository.TernakRepository

class TernakApplication : Application() {
    lateinit var tokenManager: TokenManager
        private set

    lateinit var repository: TernakRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        val apiService = RetrofitClient.createApiService(tokenManager)
        repository = TernakRepository(apiService, tokenManager)
    }
}