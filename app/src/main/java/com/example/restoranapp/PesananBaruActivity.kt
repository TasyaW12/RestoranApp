
package com.example.restoranapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.restoranapp.data.api.RetrofitClient
import com.example.restoranapp.data.model.MenuItem
import com.example.restoranapp.data.model.PesananRequest
import com.example.restoranapp.data.model.PesananItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

class PesananBaruActivity : AppCompatActivity() {

    private lateinit var etNomorMeja: EditText
    private lateinit var containerPilihanMenu: LinearLayout
    private lateinit var tvTotalPesanan: TextView
    private lateinit var tvPesanMenu: TextView
    private lateinit var progressMenu: ProgressBar
    private lateinit var btnKirimPesanan: Button
    private lateinit var btnKembaliMenu: Button

    private val daftarMenu = mutableListOf<MenuItem>()
    private val inputJumlah = mutableMapOf<String, EditText>()

    private val formatRupiah =
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    // Menyimpan request jika perlu mencoba ulang
    private var pendingKey: String? = null
    private var pendingRequest: PesananRequest? = null
    private var sedangMengirim = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pesanan_baru)

        etNomorMeja = findViewById(R.id.etNomorMeja)
        containerPilihanMenu =
            findViewById(R.id.containerPilihanMenu)
        tvTotalPesanan = findViewById(R.id.tvTotalPesanan)
        tvPesanMenu = findViewById(R.id.tvPesanMenu)
        progressMenu = findViewById(R.id.progressMenu)
        btnKirimPesanan = findViewById(R.id.btnKirimPesanan)
        btnKembaliMenu = findViewById(R.id.btnKembaliMenu)

        btnKembaliMenu.setOnClickListener {
            finish()
        }

        btnKirimPesanan.setOnClickListener {
            kirimPesanan()
        }

        muatMenu()
    }

    // Mengambil menu dari API
    private fun muatMenu() {
        progressMenu.visibility = View.VISIBLE
        tvPesanMenu.text = "Mengambil daftar menu..."
        tvPesanMenu.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getMenu()
                }

                if (response.isSuccessful) {
                    val data = response.body()?.data

                    if (data.isNullOrEmpty()) {
                        tvPesanMenu.text =
                            "Belum ada menu makanan tersedia."
                    } else {
                        daftarMenu.clear()
                        daftarMenu.addAll(data)

                        tampilkanPilihanMenu()

                        tvPesanMenu.visibility = View.GONE
                    }

                } else {
                    tvPesanMenu.text =
                        "Gagal mengambil menu: HTTP ${response.code()}"
                }

            } catch (e: Exception) {
                tvPesanMenu.text =
                    "Koneksi gagal: ${e.message}"
            } finally {
                progressMenu.visibility = View.GONE
            }
        }
    }

    // Menampilkan daftar menu dan input jumlah
    private fun tampilkanPilihanMenu() {

        containerPilihanMenu.removeAllViews()
        inputJumlah.clear()

        for (menu in daftarMenu) {

            val kode = menu.kodeMakanan

            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 20, 24, 20)
                setBackgroundColor(
                    android.graphics.Color.WHITE
                )
                elevation = 4f
            }

            val tvNama = TextView(this).apply {
                text = menu.namaMakanan
                textSize = 18f
                setTextColor(
                    android.graphics.Color.rgb(23, 50, 77)
                )
            }

            val tvHarga = TextView(this).apply {
                text = formatRupiah.format(menu.hargaRupiah)
                textSize = 15f
            }

            val etJumlah = EditText(this).apply {
                hint = "Jumlah porsi"
                inputType =
                    android.text.InputType.TYPE_CLASS_NUMBER
                setSingleLine()
            }

            inputJumlah[kode] = etJumlah

            etJumlah.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    hitungTotal()
                }

                override fun afterTextChanged(s: Editable?) {}
            })

            itemLayout.addView(tvNama)
            itemLayout.addView(tvHarga)
            itemLayout.addView(etJumlah)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.bottomMargin = 20

            containerPilihanMenu.addView(itemLayout, params)
        }
    }

    // Menghitung total harga
    private fun hitungTotal() {

        var total = 0L

        for (menu in daftarMenu) {

            val jumlah = inputJumlah[menu.kodeMakanan]
                ?.text.toString().toIntOrNull() ?: 0

            total += menu.hargaRupiah.toLong() * jumlah
        }

        tvTotalPesanan.text = formatRupiah.format(total)
    }

    // Validasi dan mengirim pesanan
    private fun kirimPesanan() {

        if (sedangMengirim) return

        val nomorMeja = etNomorMeja.text.toString()
            .trim().toIntOrNull()

        if (nomorMeja == null || nomorMeja !in 1..999) {
            etNomorMeja.error =
                "Nomor meja harus 1 sampai 999"
            return
        }

        // Gunakan request yang sama saat mencoba ulang
        // request yang hasilnya belum diketahui.
        val request = pendingRequest ?: run {

            val items = mutableListOf<PesananItem>()

            for (menu in daftarMenu) {

                val jumlah = inputJumlah[menu.kodeMakanan]
                    ?.text.toString().toIntOrNull() ?: 0

                if (jumlah < 0 || jumlah > 999) {
                    Toast.makeText(
                        this,
                        "Jumlah porsi maksimal 999",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                if (jumlah > 0) {
                    items.add(
                        PesananItem(
                            kode_makanan = menu.kodeMakanan,
                            jumlah_porsi = jumlah
                        )
                    )
                }
            }

            if (items.isEmpty()) {
                Toast.makeText(
                    this,
                    "Pilih minimal satu makanan!",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            if (items.size > 50) {
                Toast.makeText(
                    this,
                    "Maksimal 50 jenis makanan",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            PesananRequest(
                nomor_meja = nomorMeja,
                items = items
            ).also {
                pendingRequest = it
                pendingKey = UUID.randomUUID().toString()
            }
        }

        if (request.nomor_meja != nomorMeja) {
            Toast.makeText(
                this,
                "Selesaikan percobaan pesanan sebelumnya dahulu.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        kirimKeServer(request)
    }

    private fun kirimKeServer(request: PesananRequest) {

        val key = pendingKey ?: return

        sedangMengirim = true
        btnKirimPesanan.isEnabled = false
        btnKirimPesanan.text = "Mengirim..."

        lifecycleScope.launch {

            try {

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.buatPesanan(
                        idempotencyKey = key,
                        request = request
                    )
                }

                if (response.isSuccessful) {

                    val data = response.body()
                        ?.getAsJsonObject("data")

                    val id = data?.get("id")?.asString
                    val status = data?.get("status")?.asString
                    val total = data?.get("total_rupiah")?.asString

                    Toast.makeText(
                        this@PesananBaruActivity,
                        "Pesanan #$id berhasil!\n" +
                                "Status: $status\n" +
                                "Total: Rp$total",
                        Toast.LENGTH_LONG
                    ).show()

                    pendingKey = null
                    pendingRequest = null

                    etNomorMeja.text.clear()

                    inputJumlah.values.forEach {
                        it.text.clear()
                    }

                    hitungTotal()

                } else {

                    val error = response.errorBody()
                        ?.string()

                    Toast.makeText(
                        this@PesananBaruActivity,
                        "Gagal: HTTP ${response.code()}\n$error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@PesananBaruActivity,
                    "Koneksi bermasalah: ${e.message}\n" +
                            "Kamu bisa mencoba ulang dengan kunci yang sama.",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                sedangMengirim = false
                btnKirimPesanan.isEnabled = true
                btnKirimPesanan.text = "Kirim Pesanan"
            }
        }
    }
}
