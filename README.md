# 🧺 LaundryPro

Aplikasi desktop manajemen usaha laundry — pencatatan pelanggan & layanan, order cucian, monitoring status pengerjaan, pembayaran dengan **kompensasi otomatis** untuk keterlambatan, hingga laporan pendapatan.

Dibangun menggunakan **Java (Swing)** untuk antarmuka dan **MySQL** (via XAMPP) sebagai basis data, sehingga dapat dijalankan sepenuhnya secara lokal tanpa koneksi internet.

> Proyek ini dikembangkan sebagai tugas mata kuliah *Pemrograman Visual*, Program Studi Informatika, Fakultas Teknik Komputer, Universitas Cokroaminoto Palopo.

---

## ✨ Fitur Utama

- **Login & Hak Akses** — dua peran pengguna: `Admin` dan `Kasir`, dengan menu navigasi yang menyesuaikan peran.
- **Data Pelanggan** — pencatatan nama, no. HP, alamat pelanggan.
- **Data Layanan** — jenis layanan (Cuci + Setrika, Cuci Kering, Setrika Saja, Express, Cuci Karpet, dll), harga per kg, estimasi waktu, status aktif/nonaktif.
- **Order Cucian** — pembuatan order baru dengan kode order otomatis, perhitungan total harga, dan estimasi tanggal selesai.
- **Monitoring Status** — pelacakan status order: `Diterima` → `Dicuci` → `Disetrika` → `Siap Diambil` → `Selesai`.
- **Kompensasi Keterlambatan Otomatis** — jika cucian selesai melewati estimasi, sistem menghitung potongan harga otomatis (persentase per hari keterlambatan, dengan batas maksimal potongan) sesuai pengaturan yang dapat dikonfigurasi.
- **Pembayaran** — pencatatan pembayaran tunai/transfer, kembalian, dan cetak nota.
- **Laporan** — rekap pendapatan berdasarkan periode.
- **Pengaturan Sistem** — konfigurasi identitas usaha, jam operasional, aturan kompensasi keterlambatan, notifikasi, dan konfirmasi hapus data.

## 🛠️ Tech Stack

| Komponen | Teknologi |
|---|---|
| Bahasa & UI | Java, Java Swing |
| Look & Feel | [FlatLaf](https://www.formdev.com/flatlaf/) `3.7.1` |
| Database | MySQL (dijalankan via XAMPP) |
| JDBC Driver | MySQL Connector/J `9.7.0` |
| IDE / Build | Apache NetBeans (project Ant) |

## 📁 Struktur Repo

```
LaundryPro/
├── LaundryPro/              # Source code project NetBeans
│   ├── src/                 # Kode sumber Java (.java) + ikon aplikasi
│   ├── nbproject/           # Konfigurasi project NetBeans (Ant)
│   ├── build.xml
│   └── manifest.mf
├── database/
│   └── laundrypro_db.sql    # Struktur & data awal database MySQL
├── docs/
│   └── Manual_Book_LaundryPro.docx
    └── Manual_Book_LaundryPro.pdf   # Manual Book / panduan penggunaan lengkap
├── .gitignore
└── README.md
```

## 🚀 Instalasi & Menjalankan Aplikasi

### 1. Persyaratan Sistem
- Windows 10/11 (64-bit)
- Java JDK 17 ke atas
- [XAMPP](https://www.apachefriends.org/) (Apache + MySQL)
- Apache NetBeans (disarankan, karena project ini berbasis project NetBeans/Ant)
- Resolusi layar minimal 1280×720

### 2. Siapkan Database
1. Jalankan modul **Apache** dan **MySQL** dari XAMPP Control Panel.
2. Buka `http://localhost/phpmyadmin`, buat database baru bernama `laundrypro_db`.
3. Import file [`database/laundrypro_db.sql`](database/laundrypro_db.sql) ke database tersebut.

### 3. Siapkan Library Eksternal
Project ini bergantung pada 2 library eksternal yang **tidak disertakan** di repo ini (karena ukuran & lisensi masing-masing library). Unduh terlebih dahulu:

| Library | Versi | Sumber |
|---|---|---|
| FlatLaf | 3.7.1 | https://repo1.maven.org/maven2/com/formdev/flatlaf/3.7.1/ |
| MySQL Connector/J | 9.7.0 | https://dev.mysql.com/downloads/connector/j/ |

Simpan kedua `.jar` tersebut di satu folder (misalnya folder `lib/` di root repo hasil clone-mu).

### 4. Buka Project di NetBeans
1. Buka NetBeans → **File → Open Project** → pilih folder `LaundryPro/LaundryPro`.
2. Klik kanan project → **Properties → Libraries** → tambahkan (Add JAR/Folder) kedua file `.jar` dari langkah 3, menggantikan referensi path lama.
3. Pastikan koneksi database di `src/KoneksiDB.java` sesuai konfigurasi MySQL lokal kamu (default: user `root`, password kosong, port `3306`).
4. Klik **Run Project** (F6).

Jika koneksi database berhasil, halaman **Login** LaundryPro akan tampil. Untuk akun login, cek/atur data pada tabel `tb_pengguna` di database (kolom `role`: `admin` atau `kasir`).

### 5. (Opsional) Build ke .jar
Setelah project berhasil dibuka dan library sudah ditambahkan, gunakan **Clean and Build** di NetBeans untuk menghasilkan `.jar` yang bisa dijalankan langsung tanpa membuka NetBeans lagi.

## 📖 Dokumentasi Lengkap

Panduan penggunaan aplikasi secara lengkap (per-modul, langkah demi langkah) tersedia di:
👉 [`docs/Manual_Book_LaundryPro.docx`](docs/Manual_Book_LaundryPro.docx)

## 🗄️ Skema Database

Database `laundrypro_db` terdiri dari 6 tabel utama:

- `tb_pengguna` — akun pengguna (admin/kasir)
- `tb_pelanggan` — data pelanggan
- `tb_layanan` — jenis & harga layanan laundry
- `tb_order` — data order cucian, status pengerjaan, dan perhitungan kompensasi keterlambatan
- `tb_pembayaran` — riwayat transaksi pembayaran
- `tb_pengaturan` — konfigurasi identitas usaha & aturan kompensasi

## 👥 Kontributor

**Kelompok 2** — Program Studi Informatika, Universitas Cokroaminoto Palopo
Mata Kuliah *Pemrograman Visual* — Dosen Pengampu: Risna Sari, S.Kom., M.Kom.
