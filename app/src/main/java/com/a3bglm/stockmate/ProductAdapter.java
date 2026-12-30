package com.a3bglm.stockmate;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

// Puts each product into one row of the RecyclerView
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> products;

    public ProductAdapter(List<Product> products) {
        this.products = products;
    }

    // Holds the views of one row
    static class ProductViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvCategory, tvPriceQuantity;

        ProductViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
            tvPriceQuantity = itemView.findViewById(R.id.tvItemPriceQuantity);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.name);
        android.widget.ImageView photo = holder.itemView.findViewById(R.id.ivItem);
        Images.show(photo, product.image);
        photo.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        if (product.image == null) { // show a box icon when there is no picture
            photo.setVisibility(View.VISIBLE);
            photo.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            photo.setImageResource(R.drawable.ic_package);
        }
        holder.tvCategory.setText(product.category);
        holder.tvPriceQuantity.setText(String.format(Locale.US,
                "ETB %,.2f\nQuantity: %,d", product.price, product.quantity));

        // Warn when fewer than 5 are left
        boolean low = product.quantity < 5;
        if (low) holder.tvPriceQuantity.append("\nLow stock");
        holder.tvPriceQuantity.setTextColor(low ? 0xFFDC2626 : 0xFF2563EB);

        android.widget.TextView description = holder.itemView.findViewById(R.id.tvItemDescription);
        description.setText(product.description);
        description.setVisibility(product.description == null || product.description.isEmpty()
                ? View.GONE : View.VISIBLE);

        // Tap or hold the picture to see it full screen
        View picture = holder.itemView.findViewById(R.id.ivItem);
        View.OnClickListener open = v -> v.getContext().startActivity(
                new Intent(v.getContext(), ImageActivity.class).putExtra("path", product.image));
        picture.setOnClickListener(product.image == null ? null : open);
        picture.setOnLongClickListener(product.image == null ? null : v -> {
            open.onClick(v);
            return true;
        });
        if (product.image == null) picture.setClickable(false);
        picture.setLongClickable(product.image != null);

        // Tapping a row opens that product
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), AddProductActivity.class);
            intent.putExtra("productId", product.id);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }
}
