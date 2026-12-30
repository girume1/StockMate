package com.a3bglm.stockmate;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        findViewById(R.id.btnBack).setOnClickListener(x -> finish());
        android.widget.Spinner spQuestion = findViewById(R.id.spQuestion);

        EditText etEmail = findViewById(R.id.etForgotEmail);
        EditText etAnswer = findViewById(R.id.etForgotAnswer);
        EditText etNew = findViewById(R.id.etNewPassword);
        etEmail.setText(getIntent().getStringExtra("userEmail"));

        findViewById(R.id.btnReset).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String answer = etAnswer.getText().toString().trim();
            String password = etNew.getText().toString();

            if (email.isEmpty()) {
                Errors.show(etEmail, "Email is required");
            } else if (answer.isEmpty()) {
                Errors.show(etAnswer, "Answer is required");
            } else if (!password.matches("(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{6,}")) {
                Errors.show(etNew, "Use 6+ characters with a letter, number and symbol");
            } else if (new DatabaseHelper(this).resetPassword(email, spQuestion.getSelectedItem() + "|" + answer, password)) {
                Toast.makeText(this, "Password changed. Please log in.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Email or answer is wrong", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
