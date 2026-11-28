package com.veltix.catatankeuangan;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.veltix.catatankeuangan.DataBase.DatabaseHelper;
import com.veltix.catatankeuangan.Utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class FormTransaksiActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private Spinner spDompet, spKategori;
    private EditText etNominal, etTanggal, etKeterangan;

    private ArrayList<Integer> listIdDompet = new ArrayList<>();
    private ArrayList<String> listNamaDompet = new ArrayList<>();

    private ArrayList<Integer> listIdKategori = new ArrayList<>();
    private ArrayList<String> listNamaKategori = new ArrayList<>();

    private int idTransaksiEdit = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_transaksi);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        TextView tvJudul = findViewById(R.id.tvJudulFormTransaksi);
        spDompet = findViewById(R.id.spDompet);
        spKategori = findViewById(R.id.spKategori);
        etNominal = findViewById(R.id.etNominal);
        etTanggal = findViewById(R.id.etTanggal);
        etKeterangan = findViewById(R.id.etKeterangan);
        Button btnSimpan = findViewById(R.id.btnSimpanTransaksi);

        muatSpinnerMaster();

        String tanggalHariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        etTanggal.setText(tanggalHariIni);

        if (getIntent().hasExtra("id_transaksi")) {
            idTransaksiEdit = getIntent().getIntExtra("id_transaksi", -1);
            tvJudul.setText("Edit Transaksi");
            btnSimpan.setText("Update Transaksi");

            int idAkun = getIntent().getIntExtra("id_akun", -1);
            int idKat = getIntent().getIntExtra("id_kategori", -1);
            double nominal = getIntent().getDoubleExtra("nominal", 0);
            String tanggal = getIntent().getStringExtra("tanggal");
            String keterangan = getIntent().getStringExtra("keterangan");

            etNominal.setText(String.valueOf((long) nominal));
            etTanggal.setText(tanggal);
            etKeterangan.setText(keterangan);

            int posAkun = listIdDompet.indexOf(idAkun);
            if (posAkun >= 0) spDompet.setSelection(posAkun);

            int posKat = listIdKategori.indexOf(idKat);
            if (posKat >= 0) spKategori.setSelection(posKat);
        }

        btnSimpan.setOnClickListener(v -> simpanTransaksi());
    }

    private void muatSpinnerMaster() {
        listIdDompet.clear();
        listNamaDompet.clear();
        listIdKategori.clear();
        listNamaKategori.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cDompet = db.rawQuery("SELECT id_akun, nama_akun FROM " + DatabaseHelper.TABLE_AKUN, null);
        while (cDompet.moveToNext()) {
            listIdDompet.add(cDompet.getInt(0));
            listNamaDompet.add(cDompet.getString(1));
        }
        cDompet.close();

        Cursor cKat = db.rawQuery("SELECT id_kategori, nama_kategori, tipe FROM " + DatabaseHelper.TABLE_KATEGORI, null);
        while (cKat.moveToNext()) {
            listIdKategori.add(cKat.getInt(0));
            listNamaKategori.add(cKat.getString(1) + " (" + cKat.getString(2) + ")");
        }
        cKat.close();

        ArrayAdapter<String> adapterDompet = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listNamaDompet);
        spDompet.setAdapter(adapterDompet);

        ArrayAdapter<String> adapterKategori = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listNamaKategori);
        spKategori.setAdapter(adapterKategori);
    }

    private void simpanTransaksi() {
        if (listIdDompet.isEmpty() || listIdKategori.isEmpty()) {
            Toast.makeText(this, "Gagal: Pastikan data Dompet & Kategori tersedia!", Toast.LENGTH_SHORT).show();
            return;
        }

        String nominalStr = etNominal.getText().toString().trim();
        String tanggal = etTanggal.getText().toString().trim();
        String keterangan = etKeterangan.getText().toString().trim();

        if (nominalStr.isEmpty() || tanggal.isEmpty() || keterangan.isEmpty()) {
            Toast.makeText(this, "Gagal: Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        double nominal = Double.parseDouble(nominalStr);
        if (nominal <= 0) {
            Toast.makeText(this, "Gagal: Nominal harus lebih dari 0!", Toast.LENGTH_SHORT).show();
            return;
        }

        int idUser = sessionManager.getUserId();
        int idAkun = listIdDompet.get(spDompet.getSelectedItemPosition());
        int idKategori = listIdKategori.get(spKategori.getSelectedItemPosition());

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id_user", idUser);
        values.put("id_akun", idAkun);
        values.put("id_kategori", idKategori);
        values.put("nominal", nominal);
        values.put("tanggal", tanggal);
        values.put("keterangan", keterangan);

        if (idTransaksiEdit == -1) {
            long hasil = db.insert(DatabaseHelper.TABLE_TRANSAKSI, null, values);
            if (hasil != -1) {
                Toast.makeText(this, "Transaksi berhasil disimpan!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal menyimpan transaksi!", Toast.LENGTH_SHORT).show();
            }
        } else {
            int baris = db.update(DatabaseHelper.TABLE_TRANSAKSI, values, "id_transaksi = ?", new String[]{String.valueOf(idTransaksiEdit)});
            if (baris > 0) {
                Toast.makeText(this, "Transaksi berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal memperbarui transaksi!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}