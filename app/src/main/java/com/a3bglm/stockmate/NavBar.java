package com.a3bglm.stockmate;

import android.app.Activity;
import android.content.Intent;

// Connects the bottom navigation buttons
public class NavBar {

    public static void setup(Activity activity) {
        // Blue for the current tab, grey for the others
        int current = activity instanceof DashboardActivity ? R.id.navHome
                : activity instanceof ProductListActivity ? R.id.navInventory : R.id.navMenu;
        for (int id : new int[]{R.id.navHome, R.id.navInventory, R.id.navMenu}) {
            android.widget.TextView tab = activity.findViewById(id);
            int color = id == current ? 0xFF2563EB : 0xFF64748B;
            tab.setTextColor(color);
            tab.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(color));
        }

        activity.findViewById(R.id.navHome).setOnClickListener(v ->
                open(activity, DashboardActivity.class));
        activity.findViewById(R.id.navInventory).setOnClickListener(v ->
                open(activity, ProductListActivity.class));
        activity.findViewById(R.id.navMenu).setOnClickListener(v ->
                open(activity, MenuActivity.class));
    }

    // The dashboard always stays underneath the other tabs
    private static void open(Activity from, Class<?> to) {
        if (to.isInstance(from)) return;
        if (to != DashboardActivity.class) {
            from.startActivity(new Intent(from, to));
        }
        if (!(from instanceof DashboardActivity)) from.finish();
    }
}
