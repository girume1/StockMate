package com.a3bglm.stockmate;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Screen that shows all saved products
public class ProductListActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private View tvEmpty;
    private TextView tvEmptyText;
    private DatabaseHelper databaseHelper;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        NavBar.setup(this);
        etSearch = findViewById(R.id.etSearch);
        findViewById(R.id.fabAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));
        rvProducts = findViewById(R.id.rvProducts);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmptyText = findViewById(R.id.tvEmptyText);
        databaseHelper = new DatabaseHelper(this);

        // Show the rows one below another
        rvProducts.setLayoutManager(new LinearLayoutManager(this));

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence t, int start, int count, int after) { }
            public void onTextChanged(CharSequence t, int start, int before, int count) { }
            public void afterTextChanged(Editable t) { showProducts(); }
        });
    }

    // Runs every time this screen appears, so the list stays up to date
    @Override
    protected void onResume() {
        super.onResume();

        showProducts();
    }

    // Shows the products whose names contain the search text
    private void showProducts() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        List<Product> products = databaseHelper.getAllProducts();
        for (int i = products.size() - 1; i >= 0; i--) {
            if (!products.get(i).name.toLowerCase().contains(query)) products.remove(i);
        }
        rvProducts.setAdapter(new ProductAdapter(products));
        tvEmptyText.setText(query.isEmpty() ? "No products yet. Tap + to add one." : "No matching products.");
        tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
