package com.veltix.catatankeuangan;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.veltix.catatankeuangan.DataBase.DatabaseHelper;
import com.veltix.catatankeuangan.Utils.SessionManager;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private TextView tvSapaUser, tvTotalSaldo, tvRingkasan;
    private EditText etCari;
    private ListView lvTransaksi;

    private ArrayList<Integer> listIdTransaksi = new ArrayList<>();
    private ArrayList<Integer> listIdAkun = new ArrayList<>();
    private ArrayList<Integer> listIdKategori = new ArrayList<>();
    private ArrayList<Double> listNominal = new ArrayList<>();
    private ArrayList<String> listTanggal = new ArrayList<>();
    private ArrayList<String> listKeterangan = new ArrayList<>();
    private ArrayList<String> listTampilan = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        dbHelper = new DatabaseHelper(this);

        tvSapaUser = findViewById(R.id.tvSapaUser);
        tvTotalSaldo = findViewById(R.id.tvTotalSaldo);
        tvRingkasan = findViewById(R.id.tvRingkasanMasukKeluar);
        etCari = findViewById(R.id.etCariTransaksi);
        lvTransaksi = findViewById(R.id.lvTransaksi);

        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnTambahTransaksi = findViewById(R.id.btnTambahTransaksi);
        Button btnKelolaMaster = findViewById(R.id.btnKelolaMaster);

        tvSapaUser.setText("Halo, " + sessionManager.getUserName() + "!");

        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Toast.makeText(this, "Berhasil Logout", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        btnTambahTransaksi.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, FormTransaksiActivity.class));
        });

        btnKelolaMaster.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, KelolaMasterActivity.class));
        });

        etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                muatDataTransaksi(s.toString().trim());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        lvTransaksi.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, FormTransaksiActivity.class);
            intent.putExtra("id_transaksi", listIdTransaksi.get(position));
            intent.putExtra("id_akun", listIdAkun.get(position));
            intent.putExtra("id_kategori", listIdKategori.get(position));
            intent.putExtra("nominal", listNominal.get(position));
            intent.putExtra("tanggal", listTanggal.get(position));
            intent.putExtra("keterangan", listKeterangan.get(position));
            startActivity(intent);
        });

        lvTransaksi.setOnItemLongClickListener((parent, view, position, id) -> {
            int idTarget = listIdTransaksi.get(position);
            String ketTarget = listKeterangan.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Transaksi")
                    .setMessage("Yakin ingin menghapus transaksi '" + ketTarget + "'?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete(DatabaseHelper.TABLE_TRANSAKSI, "id_transaksi = ?", new String[]{String.valueOf(idTarget)});
                        Toast.makeText(this, "Transaksi berhasil dihapus!", Toast.LENGTH_SHORT).show();
                        muatDataTransaksi(etCari.getText().toString().trim());
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatDataTransaksi(etCari.getText().toString().trim());
    }

    private void muatDataTransaksi(String keyword) {
        listIdTransaksi.clear();
        listIdAkun.clear();
        listIdKategori.clear();
        listNominal.clear();
        listTanggal.clear();
        listKeterangan.clear();
        listTampilan.clear();

        int userId = sessionManager.getUserId();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        double saldoAwalDompet = 0;
        Cursor cDompet = db.rawQuery("SELECT SUM(saldo_awal) FROM " + DatabaseHelper.TABLE_AKUN, null);
        if (cDompet.moveToFirst()) {
            saldoAwalDompet = cDompet.getDouble(0);
        }
        cDompet.close();

        String sql = "SELECT t.id_transaksi, t.id_akun, t.id_kategori, t.nominal, t.tanggal, t.keterangan, " +
                "a.nama_akun, k.nama_kategori, k.tipe " +
                "FROM " + DatabaseHelper.TABLE_TRANSAKSI + " t " +
                "INNER JOIN " + DatabaseHelper.TABLE_AKUN + " a ON t.id_akun = a.id_akun " +
                "INNER JOIN " + DatabaseHelper.TABLE_KATEGORI + " k ON t.id_kategori = k.id_kategori " +
                "WHERE t.id_user = ? AND (t.keterangan LIKE ? OR k.nama_kategori LIKE ? OR a.nama_akun LIKE ?) " +
                "ORDER BY t.tanggal DESC, t.id_transaksi DESC";

        String likeParam = "%" + keyword + "%";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId), likeParam, likeParam, likeParam});

        double totalMasuk = 0;
        double totalKeluar = 0;

        while (c.moveToNext()) {
            int idTrx = c.getInt(0);
            int idAkun = c.getInt(1);
            int idKat = c.getInt(2);
            double nominal = c.getDouble(3);
            String tanggal = c.getString(4);
            String ket = c.getString(5);
            String namaAkun = c.getString(6);
            String namaKat = c.getString(7);
            String tipe = c.getString(8);

            if ("Pemasukan".equals(tipe)) {
                totalMasuk += nominal;
            } else {
                totalKeluar += nominal;
            }

            listIdTransaksi.add(idTrx);
            listIdAkun.add(idAkun);
            listIdKategori.add(idKat);
            listNominal.add(nominal);
            listTanggal.add(tanggal);
            listKeterangan.add(ket);

            String tanda = "Pemasukan".equals(tipe) ? "+" : "-";
            listTampilan.add("[" + tanggal + "] " + ket + "\n" +
                    namaKat + " (" + namaAkun + ")  |  " + tanda + " Rp " + String.format("%,.0f", nominal));
        }
        c.close();

        double sisaSaldo = saldoAwalDompet + totalMasuk - totalKeluar;
        tvTotalSaldo.setText("Sisa Saldo: Rp " + String.format("%,.0f", sisaSaldo));
        tvRingkasan.setText("Masuk: Rp " + String.format("%,.0f", totalMasuk) +
                "  |  Keluar: Rp " + String.format("%,.0f", totalKeluar));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listTampilan);
        lvTransaksi.setAdapter(adapter);
    }
}