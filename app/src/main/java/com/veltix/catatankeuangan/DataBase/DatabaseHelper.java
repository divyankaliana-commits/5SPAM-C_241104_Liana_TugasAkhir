package com.veltix.catatankeuangan.DataBase;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "keuangan_mahasiswa.db";
    public static final int DATABASE_VERSION = 1;

    // Nama Tabel
    public static final String TABLE_USERS = "users";
    public static final String TABLE_AKUN = "akun_dompet";
    public static final String TABLE_KATEGORI = "kategori";
    public static final String TABLE_TRANSAKSI = "transaksi";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Wajib diaktifkan agar relasi FOREIGN KEY bekerja di SQLite
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Tabel Users
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                "id_user INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama TEXT NOT NULL, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL)";
        db.execSQL(createUsers);

        // 2. Tabel Akun Dompet (Master 1)
        String createAkun = "CREATE TABLE " + TABLE_AKUN + " (" +
                "id_akun INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama_akun TEXT NOT NULL, " +
                "saldo_awal REAL DEFAULT 0)";
        db.execSQL(createAkun);

        // 3. Tabel Kategori (Master 2)
        String createKategori = "CREATE TABLE " + TABLE_KATEGORI + " (" +
                "id_kategori INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama_kategori TEXT NOT NULL, " +
                "tipe TEXT NOT NULL)"; // 'Pemasukan' atau 'Pengeluaran'
        db.execSQL(createKategori);

        // 4. Tabel Transaksi (Memiliki 3 Foreign Key)
        String createTransaksi = "CREATE TABLE " + TABLE_TRANSAKSI + " (" +
                "id_transaksi INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_user INTEGER NOT NULL, " +
                "id_akun INTEGER NOT NULL, " +
                "id_kategori INTEGER NOT NULL, " +
                "nominal REAL NOT NULL, " +
                "tanggal TEXT NOT NULL, " +
                "catatan TEXT, " +
                "FOREIGN KEY(id_user) REFERENCES " + TABLE_USERS + "(id_user) ON DELETE CASCADE, " +
                "FOREIGN KEY(id_akun) REFERENCES " + TABLE_AKUN + "(id_akun) ON DELETE RESTRICT, " +
                "FOREIGN KEY(id_kategori) REFERENCES " + TABLE_KATEGORI + "(id_kategori) ON DELETE RESTRICT)";
        db.execSQL(createTransaksi);

        // Data awal default untuk Dompet dan Kategori agar aplikasi langsung siap pakai
        db.execSQL("INSERT INTO " + TABLE_AKUN + " (nama_akun, saldo_awal) VALUES ('Tunai (Cash)', 500000), ('Bank BCA', 1500000), ('DANA / E-Wallet', 250000)");
        db.execSQL("INSERT INTO " + TABLE_KATEGORI + " (nama_kategori, tipe) VALUES ('Makan & Minum', 'Pengeluaran'), ('Transportasi / Bensin', 'Pengeluaran'), ('Uang Saku / Gaji', 'Pemasukan')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSAKSI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_KATEGORI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_AKUN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}
