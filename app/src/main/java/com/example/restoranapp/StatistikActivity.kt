
package com.example.restoranapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.PesananRiwayat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class StatistikActivity : AppCompatActivity() {

    // Tombol
    private lateinit var btnPilihTanggalAwal: Button
    private lateinit var btnPilihTanggalAkhir: Button
    private lateinit var btnTampilkanStatistik: Button
    private lateinit var btnKembaliStatistik: Button

    // Tampilan tanggal
    private lateinit var tvTanggalAwal: TextView
    private lateinit var tvTanggalAkhir: TextView

    // Tampilan statistik
    private lateinit var progressStatistik: ProgressBar
    private lateinit var tvPesanStatistik: TextView
    private lateinit var tvTotalPesanan: TextView
    private lateinit var tvJumlahBaru: TextView
    private lateinit var tvJumlahDiproses: TextView
    private lateinit var tvJumlahSelesai: TextView
    private lateinit var tvJumlahDibatalkan: TextView
    private lateinit var tvNilaiPesananSelesai: TextView

    // Tanggal awal dan akhir kosong ketika halaman pertama dibuka
    private var tanggalAwal: LocalDate? = null
    private var tanggalAkhir: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistik)

        inisialisasiView()
        tampilkanTanggal()
        aturTombol()
    }

    // Menghubungkan komponen Kotlin dengan ID pada XML
    private fun inisialisasiView() {
        btnPilihTanggalAwal = findViewById(R.id.btnPilihTanggalAwal)
        btnPilihTanggalAkhir = findViewById(R.id.btnPilihTanggalAkhir)
        btnTampilkanStatistik = findViewById(R.id.btnTampilkanStatistik)
        btnKembaliStatistik = findViewById(R.id.btnKembaliStatistik)
        tvTanggalAwal = findViewById(R.id.tvTanggalAwal)
        tvTanggalAkhir = findViewById(R.id.tvTanggalAkhir)
        progressStatistik = findViewById(R.id.progressStatistik)
        tvPesanStatistik = findViewById(R.id.tvPesanStatistik)
        tvTotalPesanan = findViewById(R.id.tvTotalPesanan)
        tvJumlahBaru = findViewById(R.id.tvJumlahBaru)
        tvJumlahDiproses = findViewById(R.id.tvJumlahDiproses)
        tvJumlahSelesai = findViewById(R.id.tvJumlahSelesai)
        tvJumlahDibatalkan = findViewById(R.id.tvJumlahDibatalkan)
        tvNilaiPesananSelesai = findViewById(R.id.tvNilaiPesananSelesai)
    }

    // Menampilkan tanggal yang sudah dipilih
    private fun tampilkanTanggal() {
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        tvTanggalAwal.text = tanggalAwal?.format(formatter) ?: "Belum dipilih"
        tvTanggalAkhir.text = tanggalAkhir?.format(formatter) ?: "Belum dipilih"
    }

    // Mengatur aksi setiap tombol
    private fun aturTombol() {
        btnPilihTanggalAwal.setOnClickListener {
            bukaDatePicker(true)
        }
        btnPilihTanggalAkhir.setOnClickListener {
            bukaDatePicker(false)
        }
        btnTampilkanStatistik.setOnClickListener {
            ambilStatistik()
        }
        btnKembaliStatistik.setOnClickListener {
            finish()
        }
    }

    // Membuka kalender untuk memilih tanggal awal atau akhir
    private fun bukaDatePicker(pilihTanggalAwal: Boolean) {
        val tanggalSekarang = LocalDate.now(ZoneId.of("Asia/Jakarta"))
        val tanggalSaatIni = if (pilihTanggalAwal) {
            tanggalAwal ?: tanggalSekarang
        } else {
            tanggalAkhir ?: tanggalSekarang }
        DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->
                val tanggalDipilih = LocalDate.of(tahun, bulan + 1, hari)
                if (pilihTanggalAwal) {
                    tanggalAwal = tanggalDipilih
                } else {
                    tanggalAkhir = tanggalDipilih
                }
                tampilkanTanggal()
            },
            tanggalSaatIni.year,
            tanggalSaatIni.monthValue - 1,
            tanggalSaatIni.dayOfMonth
        ).show()
    }

    // Mengambil dan menampilkan statistik berdasarkan rentang tanggal
    private fun ambilStatistik() {
        val awal = tanggalAwal
        val akhir = tanggalAkhir
        // Memastikan kedua tanggal sudah dipilih
        if (awal == null || akhir == null) {
            Toast.makeText(
                this,
                "Silakan pilih tanggal awal dan tanggal akhir.",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        // Memastikan tanggal awal tidak melewati tanggal akhir
        if (awal.isAfter(akhir)) {
            Toast.makeText(
                this,
                "Tanggal awal tidak boleh lebih besar dari tanggal akhir.",
                Toast.LENGTH_LONG
            ).show()

            return
        }
        progressStatistik.visibility = View.VISIBLE
        btnTampilkanStatistik.isEnabled = false
        tvPesanStatistik.visibility = View.VISIBLE
        tvPesanStatistik.text = "Sedang mengambil data statistik..."
        lifecycleScope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) {
                    hitungStatistik(
                        tanggalAwal = awal.toString(),
                        tanggalAkhir = akhir.toString()
                    )
                }
                // Menampilkan total pesanan
                tvTotalPesanan.text = "Total Pesanan: ${hasil.total}"
                // Menampilkan jumlah berdasarkan status
                tvJumlahBaru.text = "Pesanan Baru: ${hasil.baru}"
                tvJumlahDiproses.text = "Pesanan Diproses: ${hasil.diproses}"
                tvJumlahSelesai.text = "Pesanan Selesai: ${hasil.selesai}"
                tvJumlahDibatalkan.text = "Pesanan Dibatalkan: ${hasil.dibatalkan}"
                // Format nilai transaksi ke Rupiah
                val formatRupiah =
                    NumberFormat.getCurrencyInstance(
                        Locale("id", "ID")
                    )
                tvNilaiPesananSelesai.text = "Total Nilai Pesanan Selesai: ${
                        formatRupiah.format(hasil.totalRupiah)
                    }"
                tvPesanStatistik.text = "Statistik berhasil dimuat."
            } catch (e: Exception) {
                tvPesanStatistik.text = "Gagal mengambil statistik: ${e.message}"
            } finally {
                progressStatistik.visibility = View.GONE
                btnTampilkanStatistik.isEnabled = true
            }
        }
    }

    // Mengambil semua pesanan berdasarkan rentang tanggal
    private suspend fun hitungStatistik(
        tanggalAwal: String,
        tanggalAkhir: String
    ): StatistikHarian {
        val semuaPesanan = mutableListOf<PesananRiwayat>()
        val cursorSudahDipakai = mutableSetOf<String>()
        var cursor: String? = null
        // Mengambil seluruh halaman data pesanan
        do {
            val response = RetrofitClient.apiService
                .getPesananBerdasarkanTanggal(
                    tanggalAwal = tanggalAwal,
                    tanggalAkhir = tanggalAkhir,
                    sebelum = cursor
                )
            if (!response.isSuccessful) {
                throw Exception(
                    "Gagal mengambil riwayat: HTTP ${response.code()}"
                )
            }
            val body = response.body()
                ?: throw Exception("Respons API kosong")
            semuaPesanan.addAll(body.data)
            cursor = body.sebelumBerikutnya
            // Mencegah cursor berulang
            if (cursor != null && !cursorSudahDipakai.add(cursor)) {
                throw Exception("Cursor halaman berulang")
            }
        } while (cursor != null)
        // Menghindari pesanan yang dihitung lebih dari satu kali
        val pesananUnik = semuaPesanan.distinctBy { it.id }
        // Menghitung jumlah pesanan berdasarkan status
        val jumlahBaru = pesananUnik.count { it.status == "baru" }
        val jumlahDiproses = pesananUnik.count { it.status == "diproses" }
        val jumlahSelesai = pesananUnik.count { it.status == "selesai" }
        val jumlahDibatalkan = pesananUnik.count { it.status == "dibatalkan" }
        // Menghitung nilai transaksi dari pesanan yang selesai
        var totalRupiah = 0
        val pesananSelesai = pesananUnik.filter {
            it.status == "selesai"
        }
        for (pesanan in pesananSelesai) {
            val detailResponse = RetrofitClient.apiService.getDetailPesanan(pesanan.id)
            if (!detailResponse.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail pesanan ${pesanan.id}"
                )
            }
            val detail = detailResponse.body()
                ?: throw Exception(
                    "Detail pesanan ${pesanan.id} kosong"
                )
            totalRupiah += detail.data.totalRupiah
        }
        // Mengembalikan hasil perhitungan statistik
        return StatistikHarian(
            total = pesananUnik.size,
            baru = jumlahBaru,
            diproses = jumlahDiproses,
            selesai = jumlahSelesai,
            dibatalkan = jumlahDibatalkan,
            totalRupiah = totalRupiah
        )
    }

    // Struktur hasil statistik
    private data class StatistikHarian(
        val total: Int,
        val baru: Int,
        val diproses: Int,
        val selesai: Int,
        val dibatalkan: Int,
        val totalRupiah: Int
    )
}
