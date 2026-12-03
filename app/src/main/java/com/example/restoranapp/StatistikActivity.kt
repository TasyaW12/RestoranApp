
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.PesananRiwayat
import kotlinx.coroutines.withContext

class StatistikActivity : AppCompatActivity() {

    private lateinit var btnPilihTanggal: Button
    private lateinit var btnTampilkanStatistik: Button
    private lateinit var btnKembaliStatistik: Button
    private lateinit var tvTanggalTerpilih: TextView
    private lateinit var progressStatistik: ProgressBar
    private lateinit var tvPesanStatistik: TextView
    private lateinit var tvTotalPesanan: TextView
    private lateinit var tvJumlahBaru: TextView
    private lateinit var tvJumlahDiproses: TextView
    private lateinit var tvJumlahSelesai: TextView
    private lateinit var tvJumlahDibatalkan: TextView
    private lateinit var tvNilaiPesananSelesai: TextView

    private var tanggalTerpilih: LocalDate =
        LocalDate.now(ZoneId.of("Asia/Jakarta"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistik)

        inisialisasiView()
        tampilkanTanggal()
        aturTombol()
    }

    private fun inisialisasiView() {
        btnPilihTanggal = findViewById(R.id.btnPilihTanggal)
        btnTampilkanStatistik = findViewById(R.id.btnTampilkanStatistik)
        btnKembaliStatistik = findViewById(R.id.btnKembaliStatistik)

        tvTanggalTerpilih = findViewById(R.id.tvTanggalTerpilih)
        progressStatistik = findViewById(R.id.progressStatistik)
        tvPesanStatistik = findViewById(R.id.tvPesanStatistik)

        tvTotalPesanan = findViewById(R.id.tvTotalPesanan)
        tvJumlahBaru = findViewById(R.id.tvJumlahBaru)
        tvJumlahDiproses = findViewById(R.id.tvJumlahDiproses)
        tvJumlahSelesai = findViewById(R.id.tvJumlahSelesai)
        tvJumlahDibatalkan = findViewById(R.id.tvJumlahDibatalkan)
        tvNilaiPesananSelesai = findViewById(R.id.tvNilaiPesananSelesai)
    }

    private fun tampilkanTanggal() {
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        tvTanggalTerpilih.text =
            "Tanggal: ${tanggalTerpilih.format(formatter)}"
    }

    private fun aturTombol() {
        btnPilihTanggal.setOnClickListener {
            bukaDatePicker()
        }

        btnTampilkanStatistik.setOnClickListener {
            ambilStatistik()
        }

        btnKembaliStatistik.setOnClickListener {
            finish()
        }
    }

    private fun bukaDatePicker() {
        DatePickerDialog(
            this,
            { _, tahun, bulan, hari ->
                tanggalTerpilih = LocalDate.of(tahun, bulan + 1, hari)
                tampilkanTanggal()
            },
            tanggalTerpilih.year,
            tanggalTerpilih.monthValue - 1,
            tanggalTerpilih.dayOfMonth
        ).show()
    }


    private fun ambilStatistik() {
        progressStatistik.visibility = View.VISIBLE
        btnTampilkanStatistik.isEnabled = false
        tvPesanStatistik.visibility = View.VISIBLE
        tvPesanStatistik.text = "Sedang mengambil data statistik..."

        lifecycleScope.launch {
            try {
                val hasil = withContext(Dispatchers.IO) {
                    hitungStatistik(tanggalTerpilih.toString())
                }

                tvTotalPesanan.text = "Total Pesanan: ${hasil.total}"
                tvJumlahBaru.text = "Pesanan Baru: ${hasil.baru}"
                tvJumlahDiproses.text = "Pesanan Diproses: ${hasil.diproses}"
                tvJumlahSelesai.text = "Pesanan Selesai: ${hasil.selesai}"
                tvJumlahDibatalkan.text = "Pesanan Dibatalkan: ${hasil.dibatalkan}"

                val formatRupiah =
                    NumberFormat.getCurrencyInstance(Locale("id", "ID"))

                tvNilaiPesananSelesai.text =
                    "Total Nilai Pesanan Selesai: ${
                        formatRupiah.format(hasil.totalRupiah)
                    }"

                tvPesanStatistik.text = "Statistik berhasil dimuat."

            } catch (e: Exception) {
                tvPesanStatistik.text =
                    "Gagal mengambil statistik: ${e.message}"
            } finally {
                progressStatistik.visibility = View.GONE
                btnTampilkanStatistik.isEnabled = true
            }
        }
    }

    private suspend fun hitungStatistik(tanggal: String): StatistikHarian {

        val semuaPesanan = mutableListOf<PesananRiwayat>()
        val cursorSudahDipakai = mutableSetOf<String>()

        var cursor: String? = null

        // Mengambil semua halaman pesanan pada tanggal terpilih
        do {
            val response = RetrofitClient.apiService
                .getPesananBerdasarkanTanggal(
                    tanggalAwal = tanggal,
                    tanggalAkhir = tanggal,
                    sebelum = cursor
                )

            if (!response.isSuccessful) {
                throw Exception("Gagal mengambil riwayat: HTTP ${response.code()}")
            }

            val body = response.body()
                ?: throw Exception("Respons API kosong")

            semuaPesanan.addAll(body.data)

            cursor = body.sebelumBerikutnya

            if (cursor != null && !cursorSudahDipakai.add(cursor)) {
                throw Exception("Cursor halaman berulang")
            }

        } while (cursor != null)

        // Menghindari pesanan yang terhitung lebih dari satu kali
        val pesananUnik = semuaPesanan.distinctBy { it.id }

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
            val detailResponse = RetrofitClient.apiService
                .getDetailPesanan(pesanan.id)

            if (!detailResponse.isSuccessful) {
                throw Exception(
                    "Gagal mengambil detail pesanan ${pesanan.id}"
                )
            }

            val detail = detailResponse.body()
                ?: throw Exception("Detail pesanan ${pesanan.id} kosong")

            totalRupiah += detail.data.totalRupiah
        }

        return StatistikHarian(
            total = pesananUnik.size,
            baru = jumlahBaru,
            diproses = jumlahDiproses,
            selesai = jumlahSelesai,
            dibatalkan = jumlahDibatalkan,
            totalRupiah = totalRupiah
        )
    }
    private data class StatistikHarian(
        val total: Int,
        val baru: Int,
        val diproses: Int,
        val selesai: Int,
        val dibatalkan: Int,
        val totalRupiah: Int
    )


}
