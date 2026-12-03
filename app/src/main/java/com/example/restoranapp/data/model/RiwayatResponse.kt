
package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class RiwayatResponse(

    @SerializedName("data")
    val data: List<PesananRiwayat>,

    @SerializedName("sebelum_berikutnya")
    val sebelumBerikutnya: String?
)

data class PesananRiwayat(

    @SerializedName("id")
    val id: String,

    @SerializedName("nomor_meja")
    val nomorMeja: Int,

    @SerializedName("status")
    val status: String,

    @SerializedName("dibuat_pada")
    val dibuatPada: String
)
