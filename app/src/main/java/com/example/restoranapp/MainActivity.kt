
package com.example.restoranapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.restoranapp.ui.MenuViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import android.content.Intent

class MainActivity : AppCompatActivity() {

    // Komponen halaman utama
    private lateinit var btnRefreshMenu: Button
    private lateinit var btnPesananBaru: Button
    private lateinit var btnRiwayat: Button
    private lateinit var btnStatistik: Button

    // Komponen daftar menu
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMessage: TextView
    private lateinit var menuContainer: LinearLayout

    // ViewModel
    private lateinit var viewModel: MenuViewModel

    // Format mata uang Rupiah
    private val formatRupiah =
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Inisialisasi ViewModel
        viewModel = ViewModelProvider(this)
            .get(MenuViewModel::class.java)

        // Menghubungkan komponen XML
        btnRefreshMenu = findViewById(R.id.btnRefreshMenu)
        btnPesananBaru = findViewById(R.id.btnPesananBaru)
        btnRiwayat = findViewById(R.id.btnRiwayat)
        btnStatistik = findViewById(R.id.btnStatistik)

        progressBar = findViewById(R.id.progressBar)
        tvMessage = findViewById(R.id.tvMessage)
        menuContainer = findViewById(R.id.menuContainer)

        // Mengamati perubahan data dari ViewModel
        amatiMenu()

        // Tombol muat ulang menu
        btnRefreshMenu.setOnClickListener {
            viewModel.loadMenu()
        }

        // Tombol pesanan baru
        btnPesananBaru.setOnClickListener {
            startActivity(
                Intent(this, PesananBaruActivity::class.java)
            )
        }

        // Tombol riwayat pesanan
        btnRiwayat.setOnClickListener {
            startActivity(
                Intent(this, RiwayatPesananActivity::class.java)
            )
        }

        // Tombol statistik harian
        btnStatistik.setOnClickListener {
            startActivity(
                Intent(this, StatistikActivity::class.java)
            )
        }

        // Memuat menu secara otomatis saat aplikasi dibuka
        viewModel.loadMenu()
    }

    // Mengamati perubahan UI State
    private fun amatiMenu() {

        lifecycleScope.launch {

            viewModel.uiState.collect { state ->

                // Menampilkan atau menyembunyikan loading
                progressBar.visibility =
                    if (state.isLoading) View.VISIBLE
                    else View.GONE

                // Menonaktifkan tombol ketika sedang memuat
                btnRefreshMenu.isEnabled = !state.isLoading

                // Menampilkan pesan error atau informasi
                if (state.error != null) {
                    tvMessage.text = state.error
                } else {
                    tvMessage.text =
                        if (state.menuList.isEmpty())
                            "Belum ada menu makanan."
                        else
                            "${state.menuList.size} menu makanan tersedia."
                }

                // Menampilkan daftar makanan
                tampilkanMenu(state.menuList)
            }
        }
    }

    // Menampilkan daftar menu dari API
    private fun tampilkanMenu(
        daftarMenu: List<com.example.restoranapp.data.model.MenuItem>
    ) {

        menuContainer.removeAllViews()

        if (daftarMenu.isEmpty()) {
            return
        }

        for (makanan in daftarMenu) {

            val itemView = TextView(this).apply {

                text = "${makanan.namaMakanan}\n" +
                        "Kode: ${makanan.kodeMakanan}\n" +
                        "Harga: ${formatRupiah.format(makanan.hargaRupiah)}"

                textSize = 16f

                setTextColor(
                    android.graphics.Color.BLACK
                )

                setPadding(24, 24, 24, 24)

                setBackgroundColor(
                    android.graphics.Color.WHITE
                )

                elevation = 4f

                // Jarak antar menu
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                params.setMargins(0, 0, 0, 16)

                layoutParams = params
            }

            menuContainer.addView(itemView)
        }
    }
}
