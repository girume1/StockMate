package com.a3bglm.stockmate;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

// Shows one product picture full screen
public class ImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ImageView picture = findViewById(R.id.ivFull);
        Images.show(picture, getIntent().getStringExtra("path"));
    }
}
