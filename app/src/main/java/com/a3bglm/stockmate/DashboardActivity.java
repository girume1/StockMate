package com.a3bglm.stockmate;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        NavBar.setup(this);
    }

    // Refresh every time the dashboard appears
    @Override
    protected void onResume() {
        super.onResume();
        DatabaseHelper db = new DatabaseHelper(this);
        String email = getIntent().getStringExtra("userEmail");
        if (email != null) {
            show(R.id.tvWelcome, "Welcome, " + db.getUsername(email) + "!");
        }
        double[] t = db.getTotals();
        show(R.id.tvTotalProducts, String.format(Locale.US, "%,d", (long) t[0]));
        show(R.id.tvTotalStock, String.format(Locale.US, "%,d", (long) t[1]));
        show(R.id.tvInventoryValue, String.format(Locale.US, "ETB %,.2f", t[2]));
    }

    private void show(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }
}
