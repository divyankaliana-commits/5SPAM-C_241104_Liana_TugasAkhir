package com.veltix.catatankeuangan;

import android.content.Intent;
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
import com.veltix.catatankeuangan.Utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        etUsername = findViewById(R.id.etLoginUsername);
        etPassword = findViewById(R.id.etLoginPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvKeRegister = findViewById(R.id.tvKeRegister);

        btnLogin.setOnClickListener(v -> prosesLogin());
        tvKeRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void prosesLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Gagal: Username dan Password wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        String passwordHash = SecurityHelper.hashPassword(password);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id_user, nama FROM " + DatabaseHelper.TABLE_USERS + " WHERE username = ? AND password_hash = ?",
                new String[]{username, passwordHash}
        );

        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(0);
            String nama = cursor.getString(1);
            cursor.close();

            sessionManager.createLoginSession(userId, nama);
            Toast.makeText(this, "Login berhasil! Selamat datang, " + nama, Toast.LENGTH_SHORT).show();

            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        } else {
            cursor.close();
            Toast.makeText(this, "Login Gagal: Username atau Password salah!", Toast.LENGTH_SHORT).show();
        }
    }
}