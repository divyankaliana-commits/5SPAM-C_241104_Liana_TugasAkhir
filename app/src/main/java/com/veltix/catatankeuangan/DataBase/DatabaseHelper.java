package com.veltix.catatankeuangan.DataBase;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "CatatanKeuangan.db";
    public static final int DATABASE_VERSION = 2;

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

        // 2. Tabel Akun Dompet
        String createAkun = "CREATE TABLE " + TABLE_AKUN + " (" +
                "id_akun INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama_akun TEXT NOT NULL, " +
                "saldo_awal REAL DEFAULT 0)";
        db.execSQL(createAkun);

        // 3. Tabel Kategori
        String createKategori = "CREATE TABLE " + TABLE_KATEGORI + " (" +
                "id_kategori INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama_kategori TEXT NOT NULL, " +
                "tipe TEXT NOT NULL)";
        db.execSQL(createKategori);

        // 4. Tabel Transaksi (Berelasi ke users, akun_dompet, dan kategori)
        String createTransaksi = "CREATE TABLE " + TABLE_TRANSAKSI + " (" +
                "id_transaksi INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_user INTEGER NOT NULL, " +
                "id_akun INTEGER NOT NULL, " +
                "id_kategori INTEGER NOT NULL, " +
                "nominal REAL NOT NULL, " +
                "tanggal TEXT NOT NULL, " +
                "keterangan TEXT, " +
                "FOREIGN KEY(id_user) REFERENCES " + TABLE_USERS + "(id_user) ON DELETE CASCADE, " +
                "FOREIGN KEY(id_akun) REFERENCES " + TABLE_AKUN + "(id_akun) ON DELETE RESTRICT, " +
                "FOREIGN KEY(id_kategori) REFERENCES " + TABLE_KATEGORI + "(id_kategori) ON DELETE RESTRICT)";
        db.execSQL(createTransaksi);

        // Data Awal (Seeder) agar saat pertama kali login Dompet & Kategori sudah terisi
        isiDataAwal(db);
    }

    private void isiDataAwal(SQLiteDatabase db) {
        // Default Akun Dompet
        ContentValues akun1 = new ContentValues();
        akun1.put("nama_akun", "Tunai");
        akun1.put("saldo_awal", 0);
        db.insert(TABLE_AKUN, null, akun1);

        ContentValues akun2 = new ContentValues();
        akun2.put("nama_akun", "Rekening Bank");
        akun2.put("saldo_awal", 0);
        db.insert(TABLE_AKUN, null, akun2);

        // Default Kategori
        ContentValues kat1 = new ContentValues();
        kat1.put("nama_kategori", "Gaji / Uang Saku");
        kat1.put("tipe", "Pemasukan");
        db.insert(TABLE_KATEGORI, null, kat1);

        ContentValues kat2 = new ContentValues();
        kat2.put("nama_kategori", "Makan & Minum");
        kat2.put("tipe", "Pengeluaran");
        db.insert(TABLE_KATEGORI, null, kat2);

        ContentValues kat3 = new ContentValues();
        kat3.put("nama_kategori", "Transportasi");
        kat3.put("tipe", "Pengeluaran");
        db.insert(TABLE_KATEGORI, null, kat3);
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