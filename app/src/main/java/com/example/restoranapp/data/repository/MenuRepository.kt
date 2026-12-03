package com.example.restoranapp.data.repository

import com.example.restoranapp.data.api.ApiService
import com.example.restoranapp.data.model.MenuResponse
import retrofit2.Response

class MenuRepository(
    private val apiService: ApiService
) {

    // Mengambil daftar menu dari server
    suspend fun getMenu(): Response<MenuResponse> {
        return apiService.getMenu()
    }
}
