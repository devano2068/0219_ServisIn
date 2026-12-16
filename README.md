# 0219_ServisIn - Aplikasi Servis Panggilan Mobile

Aplikasi Mobile **ServisIn** berbasis Android (Jetpack Compose) yang dirancang untuk memudahkan pelanggan dalam memesan berbagai layanan servis panggilan (seperti servis AC, kulkas, mesin cuci, dll.) secara cepat, efisien, dan terpercaya, serta dilengkapi dengan sistem manajemen dan verifikasi untuk Admin.

---

## 📌 Informasi Repository

* **Mobile Repository**: [0219_ServisIn](https://github.com/devano2068/0219_ServisIn)
* **API Repository**: [0219_API_ServisIn](https://github.com/devano2068/0219_API_ServisIn)

---

## 🚀 Fitur Utama

### 👤 Fitur Pelanggan (User)
* **Autentikasi & Akun**: Registrasi dan Login dengan enkripsi password & token JWT, dilengkapi validasi format input real-time (Nama, Email, No. HP, Password).
* **Daftar Jasa**: Menampilkan katalog jasa servis yang tersedia beserta harga, estimasi waktu, dan deskripsi layanan.
* **Pemesanan Jadwal**: Formulir pemesanan jadwal servis lengkap dengan pemilih tanggal, pemilih jam, alamat lokasi, dan catatan khusus.
* **Riwayat & Status Pesanan**: Menampilkan daftar pesanan saya lengkap dengan status (`PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`).
* **Pembayaran & Upload Bukti**: Upload foto bukti transfer/pembayaran langsung dari aplikasi.
* **Kelola Pesanan**: Opsi untuk mengubah jadwal (reschedule) atau membatalkan pesanan sebelum diproses.

### 🛠️ Fitur Admin (Dashboard Admin)
* **Kelola Pesanan Masuk**: Verifikasi bukti transaksi transfer/pembayaran pelanggan (terima / tolak).
* **Penugasan Teknisi**: Menugaskan teknisi yang tersedia (*AVAILABLE*) ke pesanan yang telah dikonfirmasi.
* **Pengaturan Jadwal**: Mengatur ulang jadwal pesanan jika diperlukan.
* **Kelola Jasa & Harga (CRUD)**: Menambah, mengubah detail/harga, mengaktifkan/menyembunyikan, dan menghapus jasa servis.

---

## 🛠️ Teknologi & Arsitektur

* **Bahasa**: Kotlin
* **UI Framework**: Jetpack Compose (Material 3 Design)
* **Arsitektur**: MVVM (Model-View-ViewModel) + StateFlow
* **Networking**: Retrofit 2 + Gson Converter + OkHttp Logging Interceptor
* **Local Storage**: Encrypted SharedPreferences / TokenManager untuk JWT Token
* **Navigation**: Jetpack Navigation Compose
* **UX Optimizations**: Fully Scrollable Layouts (`LazyColumn` & `verticalScroll`) dengan dukungan gestur **Mouse Wheel & Touchpad (Trackpad)**.

---

## 📅 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **ServisIn** yang direkonstruksi secara riil berdasarkan riwayat git commit dari **Pertemuan 9 hingga Pertemuan 16**:

### 🗓️ Pertemuan 9 - 10 (Inisialisasi & Fondasi Proyek)
* **Inisialisasi & Setup Lingkungan** (`c4ec187`, `acde476`, `35a65b3`, `6cd1d5c`): Initial commit, penambahan dokumen Spesifikasi Kebutuhan Perangkat Lunak (`SRS_ServisIn_0219.pdf`), setup Gradle, Kotlin, dan inisialisasi Android Studio Jetpack Compose project.
* **Pondasi Manajemen Data & Network** (`9d3a455`, `93445d7`): Pembuatan struktur package (`data`, `navigation`, `ui`), konfigurasi `RetrofitClient`, definisi data model (`AuthModels`, `ServiceModels`, `BookingModels`), dan integrasi CRUD Jasa awal.

### 🗓️ Pertemuan 11 - 12 (Integrasi Backend, Penugasan & Pemisahan Repo API)
* **Fitur Pesanan & Teknisi** (`51c4ddd`, `f6a06b9`, `7d952fe`): Pembuatan endpoint & model penugasan teknisi, logika pembuatan pesanan, ubah jadwal, serta pembatalan pesanan.
* **Pemisahan Repository API & Auth State** (`31478e8`, `d8fe674`, `691be5f`): Pemindahan file backend ExpressJS/Node.js ke repository `0219_API_ServisIn`, pembaruan `.gitignore`, serta pemantapan `TokenManager` & `AuthViewModel` untuk manajemen sesi token JWT.

### 🗓️ Pertemuan 13 - 14 (Desain UI/UX & Komponen Interaktif)
* **Pondasi UI & Komponen Global** (`e7ae11c`, `526d74a`): Pembuatan komponen UI reusable (`ConfirmDialog`, `ResultDialog`), notifikasi gaya toast (`ToastHost`), pembaruan `AuthHeader`, serta peremajaan tema warna `BrandTeal`.
* **Fitur Pelanggan & Navigasi Utama** (`5b9120c`): Pembuatan `MainTabs` (Bottom Navigation), daftar jasa interaktif dengan greeting banner, serta layar *Pesanan Saya* dengan fitur pembayaran, upload bukti, ubah jadwal, dan pembatalan pesanan.

### 🗓️ Pertemuan 15 - 16 (Dashboard Admin, Validasi & Optimasi Scrollable)
* **Dasbor Admin & Pengelolaan Sistem** (`be48c7c`): Pembuatan `AdminTabs` untuk mengelola pesanan masuk, verifikasi bukti pembayaran, penugasan teknisi, reschedule, serta kelola CRUD jasa dan harga.
* **Validasi Input Real-Time** (`4df0adc`): Implementasi validator real-time untuk nama lengkap, email, nomor HP, dan password pada layar registrasi.
* **Optimasi Scrollable & Input Mouse/Touchpad** (`8b4c6e0`): Penambahan dukungan scroll murni (`LazyColumn` & `verticalScroll`) dengan padding bawah adaptif (96dp) serta penambahan modifier `supportMouseScroll` untuk gestur Mouse Wheel & Touchpad.

---

## 📱 Cara Menjalankan Aplikasi

1. Clone repository ini:
   ```bash
   git clone https://github.com/devano2068/0219_ServisIn.git
   ```
2. Buka proyek di **Android Studio** (2024.1 / 2026.1+).
3. Pastikan backend server dari [0219_API_ServisIn](https://github.com/devano2068/0219_API_ServisIn) sudah berjalan.
4. Sesuaikan `BASE_URL` pada `app/src/main/java/com/example/a0219_servisin/data/remote/RetrofitClient.kt` jika menggunakan IP lokal / emulator (default: `http://10.0.2.2:3000/api/`).
5. Sync Gradle dan jalankan aplikasi di Emulator atau Perangkat Android fisik.
