package com.a3bglm.stockmate;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;


import androidx.appcompat.app.AppCompatActivity;

import android.util.Patterns;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // If someone is already logged in, skip the login screen
        String savedEmail = getSharedPreferences("session", MODE_PRIVATE)
                .getString("userEmail", null);
        if (savedEmail != null) {
            Intent dashboard = new Intent(this, DashboardActivity.class);
            dashboard.putExtra("userEmail", savedEmail);
            startActivity(dashboard);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);

        // Connect XML components
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Login button
        btnLogin.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty()) {
                Errors.show(etEmail, "Email is required");
            }
            else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Errors.show(etEmail, "Enter a valid email");
            }
            else if (password.isEmpty()) {
                Errors.show(etPassword, "Password is required");
            }
            else if (password.length() < 6) {
                Errors.show(etPassword, "Password must be at least 6 characters");
            }
            else {

                boolean validUser = databaseHelper.checkUser(email, password);

                if (validUser) {

                    Toast.makeText(
                            MainActivity.this,
                            "Login successful!",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(
                            MainActivity.this,
                            DashboardActivity.class
                    );

                    intent.putExtra("userEmail", email);

                    // Remember who is logged in
                    getSharedPreferences("session", MODE_PRIVATE)
                            .edit().putString("userEmail", email).apply();

                    startActivity(intent);
                    finish();


                } else {

                    Toast.makeText(
                            MainActivity.this,
                            "Invalid email or password!",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

        });

        // Forgot password link
        findViewById(R.id.tvForgot).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ForgotPasswordActivity.class);
            intent.putExtra("userEmail", etEmail.getText().toString().trim());
            startActivity(intent);
        });

        // Registration link
        tvRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
        });

    }
}
