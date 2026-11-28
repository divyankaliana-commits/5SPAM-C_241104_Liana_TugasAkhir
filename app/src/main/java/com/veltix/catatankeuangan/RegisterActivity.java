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
        etNama = findViewById(R.id.etRegNama);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvKeLogin = findViewById(R.id.tvKeLogin);

        btnRegister.setOnClickListener(v -> prosesDaftar());
        tvKeLogin.setOnClickListener(v -> finish());
    }

    private void prosesDaftar() {
        String nama = etNama.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Gagal: Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT id_user FROM " + DatabaseHelper.TABLE_USERS + " WHERE username = ?", new String[]{username});
        if (cursor.getCount() > 0) {
            cursor.close();
            Toast.makeText(this, "Gagal: Username sudah terdaftar!", Toast.LENGTH_SHORT).show();
            return;
        }
        cursor.close();

        String passwordHash = SecurityHelper.hashPassword(password);

        ContentValues values = new ContentValues();
        values.put("nama", nama);
        values.put("username", username);
        values.put("password_hash", passwordHash);

        long result = db.insert(DatabaseHelper.TABLE_USERS, null, values);
        if (result != -1) {
            Toast.makeText(this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Registrasi gagal terjadi kesalahan!", Toast.LENGTH_SHORT).show();
        }
    }
}