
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
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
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

            // KARTU MENU
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(18), dp(16), dp(18), dp(16))

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(16).toFloat()
                    setStroke(dp(1), Color.parseColor("#EEE7DE"))
                }

                elevation = dp(3).toFloat()
            }

            // BARIS ATAS: NAMA DAN KODE MENU
            val header = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            // NAMA MAKANAN
            val namaMenu = TextView(this).apply {
                text = makanan.namaMakanan
                textSize = 17f
                setTextColor(Color.parseColor("#29352F"))
                setTypeface(null, Typeface.BOLD)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            // LABEL KODE MENU
            val kodeMenu = TextView(this).apply {
                text = makanan.kodeMakanan
                textSize = 11f
                setTextColor(Color.parseColor("#A95632"))
                setTypeface(null, Typeface.BOLD)

                setPadding(
                    dp(10),
                    dp(6),
                    dp(10),
                    dp(6)
                )

                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#F5E9DF"))
                    cornerRadius = dp(8).toFloat()
                }
            }

            header.addView(namaMenu)
            header.addView(kodeMenu)

            // LABEL HARGA
            val labelHarga = TextView(this).apply {
                text = "HARGA"
                textSize = 10f
                setTextColor(Color.parseColor("#93877A"))
                setTypeface(null, Typeface.BOLD)
                letterSpacing = 0.12f

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(14)
                }
            }

            // NOMINAL HARGA
            val hargaMenu = TextView(this).apply {
                text = formatRupiah.format(makanan.hargaRupiah)
                textSize = 18f
                setTextColor(Color.parseColor("#A95632"))
                setTypeface(null, Typeface.BOLD)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dp(3)
                }
            }

            // SUSUN KOMPONEN KARTU
            card.addView(header)
            card.addView(labelHarga)
            card.addView(hargaMenu)

            // JARAK ANTARKARTU
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }

            card.layoutParams = params

            menuContainer.addView(card)
        }
    }

    // Mengubah satuan dp menjadi pixel
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

}
