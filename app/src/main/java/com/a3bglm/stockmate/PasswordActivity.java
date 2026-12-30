package com.a3bglm.stockmate;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        EditText etCurrent = findViewById(R.id.etCurrent);
        EditText etNew = findViewById(R.id.etNew);
        EditText etConfirm = findViewById(R.id.etConfirm);
        DatabaseHelper db = new DatabaseHelper(this);
        String email = getSharedPreferences("session", MODE_PRIVATE).getString("userEmail", "");

        findViewById(R.id.btnPassword).setOnClickListener(v -> {
            String password = etNew.getText().toString();
            if (!db.checkUser(email, etCurrent.getText().toString())) {
                Errors.show(etCurrent, "Current password is wrong");
            } else if (!password.matches("(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{6,}")) {
                Errors.show(etNew, "Use 6+ characters with a letter, number and symbol");
            } else if (!password.equals(etConfirm.getText().toString())) {
                Errors.show(etConfirm, "Passwords do not match");
            } else {
                db.changePassword(email, password);
                Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
