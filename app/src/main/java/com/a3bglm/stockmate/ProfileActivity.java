package com.a3bglm.stockmate;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String email;

    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                String path = Images.copy(this, uri);
                if (path == null) return;
                db.updateUser(email, "photo", path);
                Images.show(findViewById(R.id.ivPhoto), path);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        db = new DatabaseHelper(this);
        email = getSharedPreferences("session", MODE_PRIVATE).getString("userEmail", "");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        EditText etUsername = findViewById(R.id.etUsername);
        etUsername.setText(db.getUsername(email));
        String photo = db.getPhoto(email);
        if (photo != null) Images.show(findViewById(R.id.ivPhoto), photo);

        findViewById(R.id.btnPhoto).setOnClickListener(v -> picker.launch("image/*"));

        findViewById(R.id.btnSaveName).setOnClickListener(v -> {
            String name = etUsername.getText().toString().trim();
            if (name.isEmpty()) {
                etUsername.setError("Name is required");
                return;
            }
            db.updateUser(email, "username", name);
            Toast.makeText(this, "Username saved", Toast.LENGTH_SHORT).show();
        });
    }
}
