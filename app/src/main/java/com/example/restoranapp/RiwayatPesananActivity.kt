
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
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.ScrollView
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
                            .getCurrencyInstance(java.util.Locale("id", "ID"))

                        // WARNA TEMA
                        val hijau = Color.parseColor("#29352F")
                        val cream = Color.parseColor("#F8F6F1")
                        val terracotta = Color.parseColor("#A95632")
                        val abu = Color.parseColor("#93877A")

                        // KONTEN DIALOG
                        val content = LinearLayout(this@RiwayatPesananActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(20), dp(18), dp(20), dp(18))
                            setBackgroundColor(Color.WHITE)
                        }

                        // JUDUL
                        val tvJudul = TextView(this@RiwayatPesananActivity).apply {
                            text = "Pesanan #${detail.id}"
                            textSize = 23f
                            setTextColor(hijau)
                            setTypeface(null, Typeface.BOLD)
                        }

                        content.addView(tvJudul)

                        // INFORMASI PESANAN
                        val info = LinearLayout(this@RiwayatPesananActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(0, dp(14), 0, dp(14))
                        }

                        fun tambahInfo(label: String, nilai: String) {
                            val tv = TextView(this@RiwayatPesananActivity).apply {
                                text = "$label: $nilai"
                                textSize = 14f
                                setTextColor(hijau)
                                setPadding(0, dp(4), 0, dp(4))
                            }
                            info.addView(tv)
                        }

                        tambahInfo("Nomor Meja", detail.nomorMeja.toString())
                        tambahInfo("Status", detail.status.uppercase())
                        tambahInfo("Dibuat", formatTanggal(detail.dibuatPada))

                        content.addView(info)

                        // GARIS PEMISAH
                        val garis = View(this@RiwayatPesananActivity).apply {
                            setBackgroundColor(Color.parseColor("#EEE7DE"))
                        }

                        content.addView(
                            garis,
                            LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(1)
                            )
                        )

                        // JUDUL DAFTAR MENU
                        val tvMenu = TextView(this@RiwayatPesananActivity).apply {
                            text = "Daftar Menu"
                            textSize = 18f
                            setTextColor(hijau)
                            setTypeface(null, Typeface.BOLD)
                            setPadding(0, dp(16), 0, dp(12))
                        }

                        content.addView(tvMenu)

                        // KARTU SETIAP MENU
                        detail.items.forEach { item ->

                            val kartuMenu = LinearLayout(
                                this@RiwayatPesananActivity
                            ).apply {
                                orientation = LinearLayout.VERTICAL
                                setPadding(dp(14), dp(12), dp(14), dp(12))

                                background = GradientDrawable().apply {
                                    setColor(cream)
                                    cornerRadius = dp(12).toFloat()
                                }
                            }

                            val nama = TextView(this@RiwayatPesananActivity).apply {
                                text = item.namaMakanan
                                textSize = 16f
                                setTextColor(hijau)
                                setTypeface(null, Typeface.BOLD)
                            }

                            val kode = TextView(this@RiwayatPesananActivity).apply {
                                text = "Kode: ${item.kodeMakanan}"
                                textSize = 12f
                                setTextColor(abu)
                                setPadding(0, dp(5), 0, dp(8))
                            }

                            val harga = TextView(this@RiwayatPesananActivity).apply {
                                text = "Harga satuan: ${rupiah.format(item.hargaSatuanRupiah)}"
                                textSize = 13f
                                setTextColor(hijau)
                            }

                            val jumlah = TextView(this@RiwayatPesananActivity).apply {
                                text = "Jumlah: ${item.jumlahPorsi} porsi"
                                textSize = 13f
                                setTextColor(hijau)
                                setPadding(0, dp(4), 0, dp(4))
                            }

                            val subtotal = TextView(this@RiwayatPesananActivity).apply {
                                text = "Subtotal: ${rupiah.format(item.subtotalRupiah)}"
                                textSize = 14f
                                setTextColor(terracotta)
                                setTypeface(null, Typeface.BOLD)
                            }

                            kartuMenu.addView(nama)
                            kartuMenu.addView(kode)
                            kartuMenu.addView(harga)
                            kartuMenu.addView(jumlah)
                            kartuMenu.addView(subtotal)

                            val params = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = dp(10)
                            }

                            content.addView(kartuMenu, params)
                        }

                        // RINGKASAN TOTAL
                        val ringkasan = LinearLayout(
                            this@RiwayatPesananActivity
                        ).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(16), dp(14), dp(16), dp(14))

                            background = GradientDrawable().apply {
                                setColor(hijau)
                                cornerRadius = dp(12).toFloat()
                            }
                        }

                        val labelTotal = TextView(this@RiwayatPesananActivity).apply {
                            text = "TOTAL PESANAN"
                            textSize = 11f
                            setTextColor(Color.parseColor("#E9C7A9"))
                            setTypeface(null, Typeface.BOLD)
                        }

                        val nilaiTotal = TextView(this@RiwayatPesananActivity).apply {
                            text = rupiah.format(detail.totalRupiah)
                            textSize = 23f
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            setPadding(0, dp(5), 0, 0)
                        }

                        ringkasan.addView(labelTotal)
                        ringkasan.addView(nilaiTotal)
                        content.addView(ringkasan)

                        // SCROLL VIEW
                        val scrollView = ScrollView(
                            this@RiwayatPesananActivity
                        ).apply {
                            addView(content)
                            isFillViewport = true
                        }

                        // DIALOG DAN TOMBOL AKSI
                        val builder = AlertDialog.Builder(
                            this@RiwayatPesananActivity
                        ).setView(scrollView)

                        when (detail.status) {

                            "baru" -> {
                                builder.setPositiveButton("Proses Pesanan") { _, _ ->
                                    konfirmasiUbahStatus(detail.id, "diproses")
                                }

                                builder.setNegativeButton("Batalkan") { _, _ ->
                                    konfirmasiUbahStatus(detail.id, "dibatalkan")
                                }

                                builder.setNeutralButton("Tutup", null)
                            }

                            "diproses" -> {
                                builder.setPositiveButton("Selesaikan") { _, _ ->
                                    konfirmasiUbahStatus(detail.id, "selesai")
                                }

                                builder.setNegativeButton("Tutup", null)
                            }

                            else -> {
                                builder.setPositiveButton("Tutup", null)
                            }
                        }

                        val dialog = builder.create()
                        dialog.show()

                        // WARNA TOMBOL DIALOG
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            ?.setTextColor(terracotta)

                        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                            ?.setTextColor(abu)

                        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                            ?.setTextColor(hijau)

                        dialog.window?.setBackgroundDrawable(
                            GradientDrawable().apply {
                                setColor(Color.WHITE)
                                cornerRadius = dp(18).toFloat()
                            }
                        )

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
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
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
