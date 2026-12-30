package com.a3bglm.stockmate;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

// Screen for adding a new product, or viewing, editing and deleting a saved one
public class AddProductActivity extends AppCompatActivity {

    private EditText etProductName, etCategory, etPrice, etQuantity, etDescription;
    private DatabaseHelper databaseHelper;
    private String imagePath;
    private final androidx.activity.result.ActivityResultLauncher<String> picker =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imagePath = Images.copy(this, uri);
                    Images.show(findViewById(R.id.ivProduct), imagePath);
                }
            });
    private int productId; // -1 means we are adding a new product

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        databaseHelper = new DatabaseHelper(this);

        // Connect Java variables to the XML views
        etProductName = findViewById(R.id.etProductName);
        etCategory = findViewById(R.id.etCategory);
        etPrice = findViewById(R.id.etPrice);
        etQuantity = findViewById(R.id.etQuantity);
        etDescription = findViewById(R.id.etDescription);
        Button btnSaveProduct = findViewById(R.id.btnSaveProduct);

        findViewById(R.id.btnImage).setOnClickListener(v -> picker.launch("image/*"));
        btnSaveProduct.setOnClickListener(v -> saveProduct());

        if (savedInstanceState != null) {
            imagePath = savedInstanceState.getString("image");
            Images.show(findViewById(R.id.ivProduct), imagePath);
        }

        // The product list sends the ID of the tapped product
        productId = getIntent().getIntExtra("productId", -1);

        if (productId != -1) {
            TextView tvFormTitle = findViewById(R.id.tvFormTitle);
            Button btnDeleteProduct = findViewById(R.id.btnDeleteProduct);

            tvFormTitle.setText("Edit product");
            btnSaveProduct.setText("Update product");
            btnDeleteProduct.setVisibility(View.VISIBLE);
            btnDeleteProduct.setOnClickListener(v -> confirmDelete());

            // Fill the form only the first time, so typing survives rotation
            if (savedInstanceState == null) {
                loadProduct();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("image", imagePath);
    }

    // Shows the saved values in the form
    private void loadProduct() {
        Product product = databaseHelper.getProduct(productId);

        if (product == null) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etProductName.setText(product.name);
        etCategory.setText(product.category);
        etPrice.setText(BigDecimal.valueOf(product.price).toPlainString());
        etQuantity.setText(String.valueOf(product.quantity));
        etDescription.setText(product.description);
        imagePath = product.image;
        Images.show(findViewById(R.id.ivProduct), imagePath);
    }

    // Asks before deleting
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (databaseHelper.deleteProduct(productId)) {
                        Toast.makeText(this, "Product deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Could not delete product", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Checks the input, then saves or updates the product
    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        String quantityText = etQuantity.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty()) {
            showError(etProductName, "Product name is required");
            return;
        }

        if (category.isEmpty()) {
            showError(etCategory, "Category is required");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            showError(etPrice, "Enter a valid price");
            return;
        }
        if (price < 0 || Double.isNaN(price) || Double.isInfinite(price)) {
            showError(etPrice, "Enter a valid price");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            showError(etQuantity, "Enter a whole number");
            return;
        }
        if (quantity < 0) {
            showError(etQuantity, "Quantity cannot be negative");
            return;
        }

        databaseHelper.pendingImage = imagePath;
        boolean saved;
        if (productId == -1) {
            saved = databaseHelper.addProduct(name, category, price, quantity, description);
        } else {
            saved = databaseHelper.updateProduct(productId, name, category,
                    price, quantity, description);
        }

        if (saved) {
            Toast.makeText(this, productId == -1 ? "Product saved" : "Product updated", Toast.LENGTH_SHORT).show();
            finish(); // close this screen and go back
        } else {
            Toast.makeText(this, "Could not save product", Toast.LENGTH_SHORT).show();
        }
    }

    // Shows an error message on the field that needs fixing
    private void showError(EditText field, String message) {
        field.setError(message);
        field.requestFocus();
    }
}
