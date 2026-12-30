package com.a3bglm.stockmate;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

// Shows Notifications or Reports, depending on the intent
public class InfoActivity extends AppCompatActivity {

    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        list = findViewById(R.id.list);

        boolean reports = getIntent().getBooleanExtra("reports", false);
        ((TextView) findViewById(R.id.tvTitle)).setText(reports ? "Reports" : "Notifications");
        DatabaseHelper db = new DatabaseHelper(this);

        if (reports) {
            double[] t = db.getTotals();
            section("SUMMARY");
            card(R.drawable.ic_package, String.format(Locale.US, "%,d products, %,d in stock",
                    (long) t[0], (long) t[1]));
            card(R.drawable.ic_chart, String.format(Locale.US, "Value: ETB %,.2f", t[2]));
        }

        section("LOW STOCK");
        boolean any = false;
        for (Product p : db.getAllProducts()) {
            if (p.quantity < 5) {
                card(R.drawable.ic_alert, p.name + "\nOnly " + p.quantity + " left");
                any = true;
            }
        }
        if (!any) card(R.drawable.ic_bell, "No low-stock products");

        if (reports) {
            section("ACTIVITY HISTORY");
            for (String entry : db.getHistory().split("\n\n")) {
                if (!entry.trim().isEmpty()) card(R.drawable.ic_history, entry.trim());
            }
        }
    }

    private void section(String name) {
        TextView label = new TextView(this);
        label.setText(name);
        label.setTextColor(0xFF64748B);
        label.setPadding(dp(8), dp(20), 0, 0);
        list.addView(label);
    }

    private void card(int icon, String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(16);
        view.setTextColor(0xFF1E293B);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setBackgroundResource(R.drawable.card);
        view.setPadding(dp(16), dp(16), dp(16), dp(16));
        view.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
        view.setCompoundDrawablePadding(dp(16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(8);
        list.addView(view, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
