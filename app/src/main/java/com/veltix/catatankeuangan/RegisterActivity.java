package com.veltix.catatankeuangan;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.veltix.catatankeuangan.DataBase.DatabaseHelper;
import com.veltix.catatankeuangan.Utils.SecurityHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNama, etUsername, etPassword;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        etNama = findViewById(R.id.etNamaRegister);
        etUsername = findViewById(R.id.etUsernameRegister);
        etPassword = findViewById(R.id.etPasswordRegister);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvKeLogin = findViewById(R.id.tvKeLogin);

        btnRegister.setOnClickListener(v -> prosesRegister());
        tvKeLogin.setOnClickListener(v -> finish());
    }

    private void prosesRegister() {
        String nama = etNama.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cek = db.rawQuery("SELECT id_user FROM " + DatabaseHelper.TABLE_USERS + " WHERE username = ?", new String[]{username});
        if (cek.moveToFirst()) {
            cek.close();
            Toast.makeText(this, "Username sudah digunakan, pilih yang lain!", Toast.LENGTH_SHORT).show();
            return;
        }
        cek.close();

        String passwordHash = SecurityHelper.hashPassword(password);
        ContentValues values = new ContentValues();
        values.put("nama", nama);
        values.put("username", username);
        values.put("password_hash", passwordHash);

        long hasil = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        if (hasil != -1) {
            Toast.makeText(this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Registrasi gagal!", Toast.LENGTH_SHORT).show();
        }
    }
}