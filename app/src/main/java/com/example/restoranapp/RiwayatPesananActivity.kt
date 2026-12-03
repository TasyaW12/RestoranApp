
package com.example.restoranapp

import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.PesananRiwayat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class RiwayatPesananActivity : AppCompatActivity() {

    private lateinit var btnRefresh: Button
    private lateinit var btnBerikutnya: Button
    private lateinit var btnKembali: Button

    private lateinit var progressBar: ProgressBar
    private lateinit var tvPesan: TextView
    private lateinit var containerRiwayat: LinearLayout

    private val daftarPesanan = mutableListOf<PesananRiwayat>()

    private var sebelumBerikutnya: String? = null
    private var sedangMemuat = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_riwayat_pesanan)

        // Menghubungkan komponen XML
        btnRefresh = findViewById(R.id.btnRefreshRiwayat)
        btnBerikutnya = findViewById(R.id.btnMuatBerikutnya)
        btnKembali = findViewById(R.id.btnKembaliRiwayat)

        progressBar = findViewById(R.id.progressRiwayat)
        tvPesan = findViewById(R.id.tvPesanRiwayat)
        containerRiwayat = findViewById(R.id.containerRiwayat)

        // Memuat riwayat pertama kali
        btnRefresh.setOnClickListener {
            muatRiwayat(halamanBaru = true)
        }

        // Memuat halaman berikutnya
        btnBerikutnya.setOnClickListener {
            muatRiwayat(halamanBaru = false)
        }

        // Kembali ke halaman sebelumnya
        btnKembali.setOnClickListener {
            finish()
        }

        muatRiwayat(halamanBaru = true)
    }

    // Mengambil riwayat dari API
    private fun muatRiwayat(halamanBaru: Boolean) {

        if (sedangMemuat) return

        if (halamanBaru) {
            daftarPesanan.clear()
            sebelumBerikutnya = null
            containerRiwayat.removeAllViews()
        }

        sedangMemuat = true
        progressBar.visibility = View.VISIBLE
        btnRefresh.isEnabled = false
        btnBerikutnya.isEnabled = false

        tvPesan.text = "Memuat riwayat pesanan..."

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getRiwayatPesanan(
                        sebelumBerikutnya
                    )
                }

                if (response.isSuccessful) {

                    val body = response.body()

                    if (body != null) {

                        val dataBaru = body.data

                        // Menghindari ID pesanan ganda
                        val idSudahAda = daftarPesanan.map {
                            it.id
                        }.toSet()

                        daftarPesanan.addAll(
                            dataBaru.filter {
                                it.id !in idSudahAda
                            }
                        )

                        sebelumBerikutnya =
                            body.sebelumBerikutnya

                        tampilkanRiwayat()

                        if (daftarPesanan.isEmpty()) {
                            tvPesan.text =
                                "Belum ada riwayat pesanan."
                        } else {
                            tvPesan.text =
                                "${daftarPesanan.size} pesanan ditampilkan."
                        }

                        btnBerikutnya.visibility =
                            if (sebelumBerikutnya != null)
                                View.VISIBLE
                            else
                                View.GONE

                    } else {
                        tvPesan.text =
                            "Respons server kosong."
                    }

                } else {

                    tvPesan.text =
                        "Gagal mengambil data: HTTP ${response.code()}"

                    Toast.makeText(
                        this@RiwayatPesananActivity,
                        "Gagal memuat riwayat pesanan.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                tvPesan.text =
                    "Koneksi gagal: ${e.message}"

            } finally {

                sedangMemuat = false
                progressBar.visibility = View.GONE
                btnRefresh.isEnabled = true
                btnBerikutnya.isEnabled = true
            }
        }
    }

    // Menampilkan daftar pesanan
    private fun tampilkanRiwayat() {

        containerRiwayat.removeAllViews()

        for (pesanan in daftarPesanan) {

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 22, 24, 22)
                setBackgroundColor(Color.WHITE)
                elevation = 4f
            }

            val tvId = TextView(this).apply {
                text = "Pesanan #${pesanan.id}"
                textSize = 19f
                setTextColor(Color.rgb(23, 50, 77))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val tvMeja = TextView(this).apply {
                text = "Nomor Meja: ${pesanan.nomorMeja}"
                textSize = 15f
                setTextColor(Color.DKGRAY)
            }

            val tvStatus = TextView(this).apply {
                text = "Status: ${pesanan.status.uppercase()}"
                textSize = 15f
                setTypeface(null, android.graphics.Typeface.BOLD)

                setTextColor(
                    when (pesanan.status) {
                        "baru" -> Color.rgb(230, 145, 30)
                        "diproses" -> Color.rgb(33, 120, 190)
                        "selesai" -> Color.rgb(30, 145, 75)
                        "dibatalkan" -> Color.rgb(210, 55, 55)
                        else -> Color.DKGRAY
                    }
                )
            }

            val tvWaktu = TextView(this).apply {
                text = "Dibuat: ${formatTanggal(pesanan.dibuatPada)}"
                textSize = 13f
                setTextColor(Color.GRAY)
            }

            val btnDetail = Button(this).apply {
                text = "Lihat Detail"

                setOnClickListener {
                    lihatDetail(pesanan.id)
                }
            }

            card.addView(tvId)
            card.addView(tvMeja)
            card.addView(tvStatus)
            card.addView(tvWaktu)
            card.addView(btnDetail)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = 18

            containerRiwayat.addView(card, params)
        }
    }

    // Mengubah timestamp UTC menjadi WIB
    private fun formatTanggal(waktu: String): String {

        return try {

            val instant = Instant.parse(waktu)

            val formatter = DateTimeFormatter.ofPattern(
                "dd-MM-yyyy HH:mm"
            ).withZone(ZoneId.of("Asia/Jakarta"))

            formatter.format(instant) + " WIB"

        } catch (e: Exception) {
            waktu
        }
    }

    // Mengambil detail pesanan dari API

    private fun lihatDetail(id: String) {

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getDetailPesanan(id)
                }

                if (response.isSuccessful) {

                    val detail = response.body()?.data

                    if (detail != null) {

                        val rupiah = java.text.NumberFormat
                            .getCurrencyInstance(
                                java.util.Locale("id", "ID")
                            )

                        val isiDetail = buildString {

                            append("Nomor Meja: ${detail.nomorMeja}\n")
                            append("Status: ${detail.status.uppercase()}\n")
                            append("Dibuat: ${formatTanggal(detail.dibuatPada)}\n")

                            append("\n========== DAFTAR MENU ==========\n\n")

                            detail.items.forEachIndexed { index, item ->

                                append("${index + 1}. ${item.namaMakanan}\n")
                                append("Kode: ${item.kodeMakanan}\n")
                                append("Harga: ${rupiah.format(item.hargaSatuanRupiah)}\n")
                                append("Jumlah: ${item.jumlahPorsi} porsi\n")
                                append("Subtotal: ${rupiah.format(item.subtotalRupiah)}\n\n")
                            }

                            append("===============================\n")
                            append("TOTAL: ${rupiah.format(detail.totalRupiah)}")
                        }


                        val dialog = AlertDialog.Builder(this@RiwayatPesananActivity)
                            .setTitle("Detail Pesanan #${detail.id}")
                            .setMessage(isiDetail)

                        when (detail.status) {

                            "baru" -> {
                                dialog.setPositiveButton("Proses Pesanan") { _, _ ->
                                    konfirmasiUbahStatus(detail.id, "diproses")
                                }

                                dialog.setNegativeButton("Batalkan Pesanan") { _, _ ->
                                    konfirmasiUbahStatus(detail.id, "dibatalkan")
                                }

                                dialog.setNeutralButton("Tutup", null)
                            }

                            "diproses" -> {
                                dialog.setPositiveButton("Selesaikan Pesanan") { _, _ ->
                                    konfirmasiUbahStatus(detail.id, "selesai")
                                }

                                dialog.setNegativeButton("Tutup", null)
                            }

                            else -> {
                                dialog.setPositiveButton("Tutup", null)
                            }
                        }

                        dialog.show()


                    } else {

                        Toast.makeText(
                            this@RiwayatPesananActivity,
                            "Data detail kosong.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {

                    Toast.makeText(
                        this@RiwayatPesananActivity,
                        "Gagal mengambil detail: HTTP ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@RiwayatPesananActivity,
                    "Kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun konfirmasiUbahStatus(
        id: String,
        statusTujuan: String
    ) {

        val pesan = when (statusTujuan) {
            "diproses" -> "Apakah pesanan #$id akan diproses?"
            "dibatalkan" -> "Apakah pesanan #$id yakin ingin dibatalkan?"
            "selesai" -> "Apakah pesanan #$id sudah selesai?"
            else -> return
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Perubahan Status")
            .setMessage(pesan)
            .setPositiveButton("Ya, Lanjutkan") { _, _ ->
                kirimPerubahanStatus(id, statusTujuan)
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun kirimPerubahanStatus(
        id: String,
        statusTujuan: String
    ) {

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {

                    RetrofitClient.apiService.ubahStatusPesanan(
                        id = id,
                        request = com.example.restoranapp.data.model.UbahStatusRequest(
                            status = statusTujuan
                        )
                    )
                }

                if (response.isSuccessful) {

                    Toast.makeText(
                        this@RiwayatPesananActivity,
                        "Status pesanan #$id berhasil diubah menjadi ${statusTujuan.uppercase()}",
                        Toast.LENGTH_LONG
                    ).show()

                    // Memuat ulang riwayat dari server
                    muatRiwayat(halamanBaru = true)

                } else {

                    val pesanError = response.errorBody()
                        ?.string() ?: "Tidak diketahui"

                    Toast.makeText(
                        this@RiwayatPesananActivity,
                        "Gagal mengubah status: HTTP ${response.code()}\n$pesanError",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@RiwayatPesananActivity,
                    "Kesalahan koneksi: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }



}
