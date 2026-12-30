package com.a3bglm.stockmate;

import android.os.Bundle;
import android.content.Intent;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etUsername, etRegEmail;
    EditText etRegPassword, etConfirmPassword, etAnswer;

    Button btnRegister;
    TextView tvLogin;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        findViewById(R.id.btnBack).setOnClickListener(x -> finish());
        android.widget.Spinner spQuestion = findViewById(R.id.spQuestion);

        etUsername = findViewById(R.id.etUsername);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        etAnswer = findViewById(R.id.etAnswer);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        databaseHelper = new DatabaseHelper(this);

        btnRegister.setOnClickListener(v -> {

            String username = etUsername.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim();
            String password = etRegPassword.getText().toString();
            String confirm = etConfirmPassword.getText().toString();

            if (username.isEmpty()) {
                Errors.show(etUsername, "Name is required");
            }
            else if (email.isEmpty()) {
                Errors.show(etRegEmail, "Email is required");
            }
            else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Errors.show(etRegEmail, "Enter a valid email");
            }
            else if (!password.matches("(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{6,}")) {
                Errors.show(etRegPassword, "Use 6+ characters with a letter, number and symbol");
            }
            else if (!password.equals(confirm)) {
                Errors.show(etConfirmPassword, "Passwords do not match");
            }
            else if (etAnswer.getText().toString().trim().isEmpty()) {
                Errors.show(etAnswer, "Answer is required");
            }
            else if (!databaseHelper.getUsername(email).isEmpty()) {
                Errors.show(etRegEmail, "This email already has an account");
                etRegEmail.requestFocus();
            }
            else {

                boolean inserted = databaseHelper.registerUser(
                        username, email, password,
                        spQuestion.getSelectedItem() + "|" + etAnswer.getText().toString().trim()
                );

                if (inserted) {

                    Toast.makeText(this,
                            "Account created successfully!",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(
                            RegisterActivity.this,
                            MainActivity.class
                    );

                    startActivity(intent);
                    finish();

                } else {

                    Toast.makeText(this,
                            "Email already exists or registration failed!",
                            Toast.LENGTH_LONG).show();
                }
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}
