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
* **Riwayat & Status Pesanan**: Menampilkan daftar pesanan saya lengkap dengan status (`PENDING`, `CONFIRMED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`).
* **Pembayaran & Upload Bukti**: Upload foto bukti transfer/pembayaran langsung dari aplikasi.
* **Kelola Pesanan**: Opsi untuk mengubah jadwal (reschedule) atau membatalkan pesanan sebelum diproses.

### 🛠️ Fitur Admin (Dashboard Admin)
* **Kelola Pesanan Masuk**: Verifikasi bukti transaksi transfer/pembayaran pelanggan (terima / tolak).
* **Penugasan Teknisi**: Menugaskan teknisi yang tersedia (*AVAILABLE*) ke pesanan yang telah dikonfirmasi.
* **Pengaturan Jadwal**: Mengatur ulang jadwal pesanan jika diperlukan.
* **Kelola Jasa & Harga (CRUD)**: Menambah, mengubah detail/harga, mengaktifkan/menyembunyikan, dan menghapus jasa servis.
* **Alur Pengerjaan**: Menandai pesanan mulai dikerjakan dan selesai.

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

## 📅 Riwayat Progres & Commit

## 📅 Riwayat Progres & Commit

| Tanggal | Ringkasan Perubahan |
| :--- | :--- |
| 27 Nov 2026 | Menambahkan dokumen SRS (`SRS_ServisIn_0219.pdf`) |
| 03 Dec 2026 | Inisialisasi repositori awal & merge branch `main` dari GitHub |
| 13 Dec 2026 | Inisialisasi proyek Android ServisIn (Compose), struktur package, dependency, dan `RetrofitClient` |
| 13 Dec 2026 | Menambahkan CRUD jasa (Admin), daftar jasa (Pelanggan), fitur pesanan, dan pengelolaan teknisi |
| 13 Dec 2026 | Memindahkan file backend ke repo API terpisah, mengabaikan `.idea`, dan melengkapi model, token manager, ViewModel, auth, serta daftar jasa |
| 18 Dec 2026 | *(Catatan lanjutan)* Aksi Admin mulai dikerjakan & tandai selesai pada pesanan *(cek `git log` jika sudah di-push)* |
| 24 Dec 2026 | *(Catatan lanjutan)* Perbaikan UI/UX Login, Register, tema warna, dan nama aplikasi *(cek `git log` jika sudah di-push)* |

---

## 📱 Cara Menjalankan Aplikasi

1. Clone repository ini:
   ```bash
   git clone [https://github.com/devano2068/0219_ServisIn.git](https://github.com/devano2068/0219_ServisIn.git)
