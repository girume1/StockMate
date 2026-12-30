package com.a3bglm.stockmate;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class SupportActivity extends AppCompatActivity {

    private static final String ENDPOINT = "https://formspree.io/f/YOUR_FORM_ID";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etMessage = findViewById(R.id.etMessage);
        Spinner spSubject = findViewById(R.id.spSubject);
        Button btnSend = findViewById(R.id.btnSend);

        String saved = getSharedPreferences("session", MODE_PRIVATE).getString("userEmail", "");
        etEmail.setText(saved);
        etName.setText(new DatabaseHelper(this).getUsername(saved));

        btnSend.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String message = etMessage.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email");
            } else if (message.isEmpty()) {
                etMessage.setError("Message is required");
            } else {
                btnSend.setEnabled(false);
                String subject = spSubject.getSelectedItem().toString();
                // Internet work must run outside the main thread
                new Thread(() -> {
                    boolean sent = send(name, email, subject, message);
                    runOnUiThread(() -> {
                        btnSend.setEnabled(true);
                        Toast.makeText(this, sent ? "Message sent" : "Could not send. Check your internet.",
                                Toast.LENGTH_LONG).show();
                        if (sent) etMessage.setText("");
                    });
                }).start();
            }
        });
    }

    private boolean send(String name, String email, String subject, String message) {
        try {
            String body = "name=" + URLEncoder.encode(name, "UTF-8")
                    + "&email=" + URLEncoder.encode(email, "UTF-8")
                    + "&subject=" + URLEncoder.encode(subject, "UTF-8")
                    + "&message=" + URLEncoder.encode(message, "UTF-8");

            HttpURLConnection c = (HttpURLConnection) new URL(ENDPOINT).openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(15000);
            c.setReadTimeout(15000);
            c.setDoOutput(true);
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            try (OutputStream out = c.getOutputStream()) {
                out.write(body.getBytes("UTF-8"));
            }
            int code = c.getResponseCode();
            c.disconnect();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            return false;
        }
    }
}
