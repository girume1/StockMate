package com.a3bglm.stockmate;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// Shows the project team members
public class TeamActivity extends AppCompatActivity {

    private static final String[][] MEMBERS = {
            {"Abiy Tekalign", ""},
            {"Amanuel Bogale", ""},
            {"Amanuel Nuri", ""},
            {"Bereket Haji", ""},
            {"Girum Adugnaw", ""},
            {"Laikemaryam Bekalu", ""},
            {"Mubarak Mohammed", ""}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        LinearLayout list = findViewById(R.id.list);

        for (String[] member : MEMBERS) {
            View row = getLayoutInflater().inflate(R.layout.item_member, list, false);
            String[] names = member[0].split(" ");
            ((TextView) row.findViewById(R.id.tvInitials))
                    .setText(names[0].substring(0, 1) + names[1].substring(0, 1));
            ((TextView) row.findViewById(R.id.tvName)).setText(member[0]);
            row.findViewById(R.id.tvId).setVisibility(View.GONE);
            list.addView(row);
        }
    }
}
