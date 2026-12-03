package com.example.restoranapp.data.model

data class PesananRequest(
    val nomor_meja: Int,
    val items: List<PesananItem>
)

data class PesananItem(
    val kode_makanan: String,
    val jumlah_porsi: Int
)
