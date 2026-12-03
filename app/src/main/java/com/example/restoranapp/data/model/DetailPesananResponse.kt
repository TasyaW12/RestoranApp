
package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class DetailPesananResponse(
    @SerializedName("data")
    val data: DetailPesanan
)

data class DetailPesanan(
    @SerializedName("id")
    val id: String,

    @SerializedName("nomor_meja")
    val nomorMeja: Int,

    @SerializedName("status")
    val status: String,

    @SerializedName("dibuat_pada")
    val dibuatPada: String,

    @SerializedName("items")
    val items: List<DetailItem>,

    @SerializedName("total_rupiah")
    val totalRupiah: Int
)

data class DetailItem(
    @SerializedName("kode_makanan")
    val kodeMakanan: String,

    @SerializedName("nama_makanan")
    val namaMakanan: String,

    @SerializedName("harga_satuan_rupiah")
    val hargaSatuanRupiah: Int,

    @SerializedName("jumlah_porsi")
    val jumlahPorsi: Int,

    @SerializedName("subtotal_rupiah")
    val subtotalRupiah: Int
)
