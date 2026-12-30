package com.a3bglm.stockmate;

// Holds the details of one product
public class Product {

    final int id;
    final String name;
    final String category;
    final double price;
    final int quantity;
    final String description;
    String image; // file path, may be null

    public Product(int id, String name, String category, double price,
                   int quantity, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.description = description;
    }
}
