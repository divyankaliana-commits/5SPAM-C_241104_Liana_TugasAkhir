package com.veltix.catatankeuangan;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.veltix.catatankeuangan.DataBase.DatabaseHelper;
import java.util.ArrayList;

public class KelolaMasterActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private boolean modeDompet = true; // true = Akun Dompet, false = Kategori
    private int editId = -1; // -1 berarti mode Tambah, selain -1 berarti mode Ubah

    private TextView tvJudulForm;
    private EditText etNama, etSaldoAwal;
    private RadioGroup rgTipe;
    private RadioButton rbPengeluaran, rbPemasukan;
    private Button btnSimpan, btnBatalEdit;
    private ListView lvData;

    private ArrayList<Integer> listId = new ArrayList<>();
    private ArrayList<String> listTampilan = new ArrayList<>();
    private ArrayList<String> listNamaAsli = new ArrayList<>();
    private ArrayList<String> listNilaiKedua = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_master);

        dbHelper = new DatabaseHelper(this);

        Button btnTabDompet = findViewById(R.id.btnTabDompet);
        Button btnTabKategori = findViewById(R.id.btnTabKategori);
        tvJudulForm = findViewById(R.id.tvJudulFormMaster);
        etNama = findViewById(R.id.etNamaMaster);
        etSaldoAwal = findViewById(R.id.etSaldoAwal);
        rgTipe = findViewById(R.id.rgTipeKategori);
        rbPengeluaran = findViewById(R.id.rbPengeluaran);
        rbPemasukan = findViewById(R.id.rbPemasukan);
        btnSimpan = findViewById(R.id.btnSimpanMaster);
        btnBatalEdit = findViewById(R.id.btnBatalEditMaster);
        lvData = findViewById(R.id.lvDataMaster);

        btnTabDompet.setOnClickListener(v -> {
            modeDompet = true;
            resetForm();
            muatData();
        });

        btnTabKategori.setOnClickListener(v -> {
            modeDompet = false;
            resetForm();
            muatData();
        });

        btnSimpan.setOnClickListener(v -> simpanData());
        btnBatalEdit.setOnClickListener(v -> resetForm());

        // Klik biasa pada item list -> Mode Ubah (Update)
        lvData.setOnItemClickListener((parent, view, position, id) -> {
            editId = listId.get(position);
            etNama.setText(listNamaAsli.get(position));
            btnSimpan.setText("Update Data");
            btnBatalEdit.setVisibility(View.VISIBLE);

            if (modeDompet) {
                tvJudulForm.setText("Edit Akun Dompet");
                etSaldoAwal.setText(listNilaiKedua.get(position));
            } else {
                tvJudulForm.setText("Edit Kategori");
                if ("Pemasukan".equals(listNilaiKedua.get(position))) {
                    rbPemasukan.setChecked(true);
                } else {
                    rbPengeluaran.setChecked(true);
                }
            }
        });

        // Tekan lama (Long Click) pada item list -> Konfirmasi Hapus (Delete)
        lvData.setOnItemLongClickListener((parent, view, position, id) -> {
            int idTarget = listId.get(position);
            String namaTarget = listNamaAsli.get(position);
            tampilkanDialogHapus(idTarget, namaTarget);
            return true;
        });

        resetForm();
        muatData();
    }

    private void resetForm() {
        editId = -1;
        etNama.setText("");
        etSaldoAwal.setText("");
        rbPengeluaran.setChecked(true);
        btnSimpan.setText("Simpan Data");
        btnBatalEdit.setVisibility(View.GONE);

        if (modeDompet) {
            tvJudulForm.setText("Tambah Akun Dompet");
            etNama.setHint("Nama Dompet (misal: Gopay / Mandiri)");
            etSaldoAwal.setVisibility(View.VISIBLE);
            rgTipe.setVisibility(View.GONE);
        } else {
            tvJudulForm.setText("Tambah Kategori Transaksi");
            etNama.setHint("Nama Kategori (misal: Belanja / Bonus)");
            etSaldoAwal.setVisibility(View.GONE);
            rgTipe.setVisibility(View.VISIBLE);
        }
    }

    private void muatData() {
        listId.clear();
        listTampilan.clear();
        listNamaAsli.clear();
        listNilaiKedua.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        if (modeDompet) {
            Cursor c = db.rawQuery("SELECT id_akun, nama_akun, saldo_awal FROM " + DatabaseHelper.TABLE_AKUN, null);
            while (c.moveToNext()) {
                int id = c.getInt(0);
                String nama = c.getString(1);
                double saldo = c.getDouble(2);
                listId.add(id);
                listNamaAsli.add(nama);
                listNilaiKedua.add(String.valueOf((long) saldo));
                listTampilan.add(nama + "\nSaldo Awal: Rp " + String.format("%,.0f", saldo));
            }
            c.close();
        } else {
            Cursor c = db.rawQuery("SELECT id_kategori, nama_kategori, tipe FROM " + DatabaseHelper.TABLE_KATEGORI, null);
            while (c.moveToNext()) {
                int id = c.getInt(0);
                String nama = c.getString(1);
                String tipe = c.getString(2);
                listId.add(id);
                listNamaAsli.add(nama);
                listNilaiKedua.add(tipe);
                listTampilan.add(nama + " [" + tipe + "]");
            }
            c.close();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listTampilan);
        lvData.setAdapter(adapter);
    }

    private void simpanData() {
        String nama = etNama.getText().toString().trim();
        if (nama.isEmpty()) {
            Toast.makeText(this, "Gagal: Nama tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        if (modeDompet) {
            String saldoStr = etSaldoAwal.getText().toString().trim();
            if (saldoStr.isEmpty()) {
                Toast.makeText(this, "Gagal: Saldo awal wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }
            values.put("nama_akun", nama);
            values.put("saldo_awal", Double.parseDouble(saldoStr));

            if (editId == -1) {
                db.insert(DatabaseHelper.TABLE_AKUN, null, values);
                Toast.makeText(this, "Dompet berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
            } else {
                db.update(DatabaseHelper.TABLE_AKUN, values, "id_akun = ?", new String[]{String.valueOf(editId)});
                Toast.makeText(this, "Dompet berhasil diperbarui!", Toast.LENGTH_SHORT).show();
            }
        } else {
            String tipe = rbPemasukan.isChecked() ? "Pemasukan" : "Pengeluaran";
            values.put("nama_kategori", nama);
            values.put("tipe", tipe);

            if (editId == -1) {
                db.insert(DatabaseHelper.TABLE_KATEGORI, null, values);
                Toast.makeText(this, "Kategori berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
            } else {
                db.update(DatabaseHelper.TABLE_KATEGORI, values, "id_kategori = ?", new String[]{String.valueOf(editId)});
                Toast.makeText(this, "Kategori berhasil diperbarui!", Toast.LENGTH_SHORT).show();
            }
        }

        resetForm();
        muatData();
    }

    private void tampilkanDialogHapus(int idTarget, String namaTarget) {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Hapus")
                .setMessage("Yakin ingin menghapus '" + namaTarget + "'?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    try {
                        if (modeDompet) {
                            db.delete(DatabaseHelper.TABLE_AKUN, "id_akun = ?", new String[]{String.valueOf(idTarget)});
                        } else {
                            db.delete(DatabaseHelper.TABLE_KATEGORI, "id_kategori = ?", new String[]{String.valueOf(idTarget)});
                        }
                        Toast.makeText(this, "Data berhasil dihapus!", Toast.LENGTH_SHORT).show();
                        resetForm();
                        muatData();
                    } catch (SQLiteConstraintException e) {
                        Toast.makeText(this, "Gagal hapus: Data masih dipakai di transaksi!", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}