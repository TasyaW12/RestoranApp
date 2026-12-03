
package com.example.restoranapp.data.api

import com.example.restoranapp.data.model.MenuResponse
import com.example.restoranapp.data.model.PesananRequest
import com.example.restoranapp.data.model.RiwayatResponse
import com.example.restoranapp.data.model.DetailPesananResponse
import com.example.restoranapp.data.model.UbahStatusRequest
import com.google.gson.JsonObject

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiService {

    // 1. Mengambil daftar menu makanan
    @GET("menu.php")
    suspend fun getMenu(): Response<MenuResponse>

    // 2. Membuat pesanan baru
    @POST("pesanan.php")
    suspend fun buatPesanan(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: PesananRequest
    ): Response<JsonObject>

    // 3. Mengambil riwayat pesanan
    @GET("pesanan.php")
    suspend fun getRiwayatPesanan(
        @Query("sebelum") sebelum: String? = null
    ): Response<RiwayatResponse>

    // 4. Mengambil detail pesanan berdasarkan ID
    @GET("pesanan.php")
    suspend fun getDetailPesanan(
        @Query("id") id: String
    ): Response<DetailPesananResponse>

    // 5. Mengubah status pesanan
    @PATCH("pesanan.php")
    suspend fun ubahStatusPesanan(
        @Query("id") id: String,
        @Body request: UbahStatusRequest
    ): Response<DetailPesananResponse>


    // Mengambil pesanan berdasarkan rentang tanggal
    @GET("pesanan.php")
    suspend fun getPesananBerdasarkanTanggal(
        @Query("tanggal_awal") tanggalAwal: String,
        @Query("tanggal_akhir") tanggalAkhir: String,
        @Query("sebelum") sebelum: String? = null
    ): Response<RiwayatResponse>



}
