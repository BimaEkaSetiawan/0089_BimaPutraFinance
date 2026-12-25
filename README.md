## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **Sistem Pencatatan Keuangan UD. Bima Putra** (`0089_BimaPutraFinance`) yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 📅 Minggu 1 (25 November 2026)

* **Inisialisasi & Setup Lingkungan** (`2985647`, `4a63813`, `61e9508`): Konfigurasi dependensi Gradle dan build proyek, pengaturan izin internet serta `network_security_config`, pembuatan `AppContainer`, dan penyusunan struktur package `data`.
* **Pondasi Navigasi, Tema & Komponen Global** (`402bd65`, `a3d0152`): Pembuatan `AppNavHost`, layar placeholder Login serta Beranda, komponen UI umum reusable, utilitas format Rupiah/tanggal, dan tema awal aplikasi.

### 📅 Minggu 2 (4 Desember 2026)

* **Sistem Autentikasi & Sesi Owner** (`3ffd9cc`, `ccbc378`, `a0a5594`, `82039dc`, `9dedbc5`): Penyimpanan token JWT menggunakan Jetpack DataStore (`TokenStore`), API dan repository autentikasi, `AuthInterceptor` & `TokenAuthenticator` (auto-refresh token), layar Login & Register, serta penjagaan navigasi dan Logout.
* **Manajemen Data Petani (CRUDS)** (`5433d95`, `2a9fff9`, `b95791e`, `33941a9`): Integrasi API dan repository petani, ViewModel daftar petani dengan pencarian, layar daftar petani, serta form tambah dan ubah data petani.
* **Manajemen Data Pelanggan/Pasar & Produk (CRUDS)** (`cdfac52`, `b0e8c84`, `5c71ffe`, `8b96df6`): Integrasi API, repository, layar daftar, dan form CRUDS untuk data pelanggan/pasar serta produk (grade Granola) beserta tampilan stok otomatis.

### 📅 Minggu 3 (13 Desember 2026 - 16 Desember 2026)

* **Transaksi Pembelian dari Petani (CRUDS)** (`852050e`, `55f466b`, `ce301bc`, `7d5151f`): Pembuatan API dan repository pembelian, layar daftar pembelian dengan pencarian, form pembelian dengan dropdown petani/produk serta perhitungan total otomatis, dan integrasi navigasi.
* **Transaksi Penjualan & Stok Otomatis** (`4b749f0`, `6189a35`, `2d5a420`): Pembuatan API dan repository penjualan serta stok, layar daftar dan form penjualan dengan validasi stok, serta tampilan ringkasan stok per grade di Beranda.
* **Pengeluaran Operasional (CRUD)** (`8243e3c`, `04320ca`, `9937609`): Pembuatan API dan repository pengeluaran operasional, layar daftar dan form pengeluaran, serta integrasi menu pengeluaran ke navigasi.
* **Refaktor Struktur MVVM** (`409008d`, `bed9808`): Penyesuaian struktur package `model` dan `viewmodel` beserta perbaikan import agar arsitektur MVVM lebih rapi.

### 📅 Minggu 4 (22 Desember 2026 - 25 Desember 2026)

* **Laporan Laba Rugi (HPP) & Ekspor CSV** (`c370149`, `643ebc7`, `7f70590`, `e112dac`, `f732e78`): Pembuatan API, repository, ViewModel laporan dengan pemilihan periode, layar laporan laba rugi (penjualan, HPP rata-rata, laba kotor/bersih, stok akhir, piutang, utang), serta fitur ekspor CSV (`CsvBuilder`).
* **Lampiran Foto Nota Lokal** (`ee4cf7d`, `83a287f`, `39bc582`, `b7954db`): Penambahan Coil dan konfigurasi `FileProvider`, pembuatan `NotaFileManager`, komponen picker foto nota (Kamera & Galeri), serta integrasi foto nota pada form pembelian dan penjualan.
* **Konfigurasi Jaringan, Tema Navy & Redesign Beranda** (`7071189`, `7c15326`, `7140732`, `e494e00`, `1075140`, `c57ca89`, `3ba9c46`, `15086e7`, `8dcf526`, `9f8e945`): Aktivasi cleartext traffic & domain lokal (`localhost`/`127.0.0.1`), penambahan endpoint `getMe`, pembaruan konfigurasi JSON & `AppNavHost`, redesign `BerandaScreen` (ringkasan stok, card menu kustom, dialog logout), palet warna Material 3 Navy, serta peningkatan `ConfirmDialog` dan `SearchBar`.
* **Audit Validasi Form, Auto-Refresh & Penanganan Error API** (`68f4a33`, `b3e0a83`, `c40217d`, `5b767b8`, `7d5e6ff`, `1d3ac9e`, `85bbd23`, `5ce9d6e`, `eb60972`, `15b2b8f`, `f518644`, `efec5be`, `41ba04a`, `bd8ad05`, `995bfea`, `5ac5be6`, `6acd27d`): Pembuatan `ApiException` & ekstensi `parseError`, refaktor penanganan error spesifik (`401`, `403`, `409`, `422`) di seluruh repository/ViewModel, penambahan scroll/`imePadding`, Toast sukses, pencegahan *double-submit*, serta pembaruan UI seluruh layar master, transaksi, pengeluaran, dan laporan.
