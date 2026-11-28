# Catatan Keuangan (Aplikasi Manajemen Keuangan Pribadi)

Tugas Akhir Mata Kuliah Pemrograman Aplikasi Mobile — **Universitas Dipa Makassar**
- **Nama Mahasiswa:** Liana
- **NIM:** 241104
- **Kelas:** 5SPAM-C

---

## Deskripsi Aplikasi
**Catatan Keuangan** adalah aplikasi mobile berbasis Android (Java & SQLite) yang dirancang untuk membantu pengguna mencatat arus pemasukan dan pengeluaran harian secara terstruktur pada berbagai akun dompet (Tunai, Bank, E-Wallet) serta memantau sisa saldo secara real-time.

---

## Fitur Utama
1. **Otentikasi & Manajemen Sesi (`LoginActivity` & `RegisterActivity`)**
    - Pendaftaran akun pengguna baru dan proses login.
    - Enkripsi password menggunakan algoritma hashing **SHA-256** (`SecurityHelper`) sehingga password tersimpan secara aman.
    - Manajemen sesi login menggunakan **SharedPreferences** (`SessionManager`) beserta fitur **Logout**.
2. **Kelola Data Master (`KelolaMasterActivity`)**
    - Operasi **CRUD Lengkap** (Tambah, Tampil, Ubah, Hapus dengan dialog konfirmasi `AlertDialog`) untuk dua entitas master: **Akun Dompet** dan **Kategori**.
    - Validasi input kosong dan proteksi relasi database (`ON DELETE RESTRICT`) agar data master yang masih digunakan pada transaksi tidak terhapus secara tidak sengaja.
3. **Pencatatan Transaksi & Dashboard Utama (`FormTransaksiActivity` & `MainActivity`)**
    - Tambah, Edit, dan Hapus transaksi pemasukan maupun pengeluaran dengan pemilihan Akun Dompet dan Kategori secara dinamis melalui `Spinner`.
    - Perhitungan otomatis **Sisa Saldo**, **Total Pemasukan**, dan **Total Pengeluaran**.
    - Query **`INNER JOIN`** antar 3 tabel (`transaksi`, `akun_dompet`, dan `kategori`) untuk menampilkan detail riwayat transaksi.
    - Fitur **Pencarian Real-Time** berdasarkan keterangan, kategori, maupun nama dompet.

---

## Struktur Database SQLite (`CatatanKeuangan.db`)
Aplikasi ini mengimplementasikan 4 tabel yang saling berelasi menggunakan **Foreign Key**:

| Nama Tabel | Kolom Utama | Keterangan |
| :--- | :--- | :--- |
| **`users`** | `id_user` (PK), `nama`, `username`, `password_hash` | Menyimpan data akun pengguna dengan password terenkripsi SHA-256. |
| **`akun_dompet`** | `id_akun` (PK), `nama_akun`, `saldo_awal` | Data master sumber dana (misal: Tunai, Bank BRI, Dana). |
| **`kategori`** | `id_kategori` (PK), `nama_kategori`, `tipe` | Data master kategori (`Pemasukan` atau `Pengeluaran`). |
| **`transaksi`** | `id_transaksi` (PK), `id_user` (FK), `id_akun` (FK), `id_kategori` (FK), `nominal`, `tanggal`, `keterangan` | Menyimpan seluruh catatan transaksi harian pengguna. |

---

## Cara Menjalankan Proyek
1. Clone repository ini:
   ```bash
   git clone [https://github.com/divyankaliana-commits/5SPAM-C_241104_Liana_TugasAkhir.git](https://github.com/divyankaliana-commits/5SPAM-C_241104_Liana_TugasAkhir.git)