package com.a3bglm.stockmate;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        NavBar.setup(this);

        for (int id : new int[]{R.id.profileCard}) {
            findViewById(id).setOnClickListener(v ->
                    startActivity(new Intent(this, ProfileActivity.class)));
        }

        findViewById(R.id.btnPasswordRow).setOnClickListener(v ->
                startActivity(new Intent(this, PasswordActivity.class)));
        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.btnNotifications).setOnClickListener(v ->
                startActivity(new Intent(this, InfoActivity.class)));
        findViewById(R.id.btnReports).setOnClickListener(v ->
                startActivity(new Intent(this, InfoActivity.class).putExtra("reports", true)));

        findViewById(R.id.btnTeam).setOnClickListener(v ->
                startActivity(new Intent(this, TeamActivity.class)));

        findViewById(R.id.btnSupport).setOnClickListener(v ->
                startActivity(new Intent(this, SupportActivity.class)));

        findViewById(R.id.btnMenuLogout).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
                            Intent login = new Intent(this, MainActivity.class);
                            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(login);
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    // Refresh name and photo after editing the profile
    @Override
    protected void onResume() {
        super.onResume();
        showProfile();
        findViewById(R.id.btnEye).setOnClickListener(v -> {
            boolean hidden = getSharedPreferences("session", MODE_PRIVATE).getBoolean("hidden", false);
            getSharedPreferences("session", MODE_PRIVATE).edit().putBoolean("hidden", !hidden).apply();
            showProfile();
        });
    }

    private void showProfile() {
        boolean hidden = getSharedPreferences("session", MODE_PRIVATE).getBoolean("hidden", false);
        String email = getSharedPreferences("session", MODE_PRIVATE).getString("userEmail", "");
        DatabaseHelper db = new DatabaseHelper(this);

        ((TextView) findViewById(R.id.tvProfile)).setText(
                db.getUsername(email) + "\n" + (hidden ? "••••••••••••" : email));
        ((android.widget.ImageButton) findViewById(R.id.btnEye))
                .setImageResource(hidden ? R.drawable.ic_eye_off : R.drawable.ic_eye);

        android.widget.ImageView avatar = findViewById(R.id.ivAvatar);
        String photo = db.getPhoto(email);
        if (photo != null) {
            Images.show(avatar, photo);
        } else {
            avatar.setImageResource(R.drawable.ic_logo);
        }
    }
}