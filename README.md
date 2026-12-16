# RESTORAN APP

## Anggota Kelompok
1. Maria Anastasya Ruli Wangge (235314110)
2. Fatma Hermione (235314190)


## Deskripsi Proyek

RESTORAN APP merupakan aplikasi berbasis Android yang dikembangkan untuk memenuhi tugas Ujian Akhir Semester (UAS) mata kuliah Pemrograman Perangkat Bergerak.

Aplikasi ini digunakan untuk membantu proses pemesanan dan pengelolaan pesanan restoran. Aplikasi dikembangkan menggunakan bahasa pemrograman Kotlin pada Android Studio dan terhubung dengan REST API untuk mengambil serta mengelola data.

## Teknologi yang Digunakan

- Android Studio
- Kotlin
- XML
- Retrofit
- Kotlin Coroutines
- REST API

## Fitur Aplikasi

1. Menampilkan daftar menu restoran.
2. Membuat pesanan baru berdasarkan menu yang tersedia.
3. Menentukan nomor meja dan jumlah setiap menu yang dipesan.
4. Menampilkan riwayat pesanan.
5. Menampilkan detail pesanan.
6. Mengubah status pesanan menjadi baru, diproses, selesai, atau dibatalkan.
7. Menampilkan statistik pesanan berdasarkan rentang tanggal.
8. Menampilkan jumlah pesanan berdasarkan status dan total nilai pesanan yang telah selesai.

## Persyaratan Sistem

Untuk menjalankan proyek, diperlukan:

- Android Studio.
- Android SDK sesuai konfigurasi proyek.
- Perangkat Android atau emulator.
- Koneksi internet untuk mengakses REST API.

## Cara Menjalankan Aplikasi melalui Android Studio

1. Unduh atau clone repository proyek dari GitHub.
2. Buka Android Studio.
3. Pilih menu **Open**.
4. Pilih folder proyek RESTORAN APP yang telah diunduh.
5. Tunggu hingga proses Gradle Sync selesai.
6. Hubungkan perangkat Android ke komputer menggunakan kabel USB atau jalankan emulator.
7. Pastikan perangkat telah terdeteksi oleh Android Studio.
8. Klik tombol **Run** untuk menjalankan aplikasi.
9. Tunggu hingga aplikasi terpasang dan terbuka pada perangkat Android atau emulator.

### Mengunduh Proyek melalui Git

Jalankan perintah berikut pada terminal:

```bash
git clone https://github.com/TasyaW12/RestoranApp.git
```

Kemudian buka folder `RestoranApp` melalui Android Studio.

## Konfigurasi REST API

Aplikasi menggunakan REST API untuk berkomunikasi dengan server dan mengelola data restoran.

Base URL API:

```text
http://203.194.114.244/api_restoran/
```

Koneksi internet diperlukan agar aplikasi dapat mengambil dan mengirim data ke server.

## Akun Uji

Aplikasi RESTORAN APP tidak menyediakan fitur login atau autentikasi pengguna menggunakan username dan password.

Oleh karena itu, pengguna tidak perlu memasukkan akun uji untuk menjalankan aplikasi. Aplikasi dapat langsung digunakan melalui halaman utama selama server REST API dapat diakses.

## File APK

File APK hasil build tersedia pada folder `release-apk` di repository.

Nama file:

`app-debug.apk`

File tersebut dapat digunakan untuk memasang aplikasi secara langsung pada perangkat Android.

## Repository GitHub

https://github.com/TasyaW12/RestoranApp

## Pengembang

Proyek ini dikembangkan untuk memenuhi tugas Ujian Akhir Semester mata kuliah Pemrograman Perangkat Bergerak.
