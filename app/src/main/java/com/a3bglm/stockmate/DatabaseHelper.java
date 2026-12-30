package com.a3bglm.stockmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StockMate.db";
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "security_answer TEXT, photo TEXT)");
        createActivityTable(db);

        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_name TEXT, " +
                "category TEXT, " +
                "price REAL, " +
                "quantity INTEGER, " +
                "description TEXT, image TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        // Keep existing data and only add the new column
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE users ADD COLUMN photo TEXT");
            db.execSQL("ALTER TABLE products ADD COLUMN image TEXT");
            createActivityTable(db);
        }
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE users ADD COLUMN security_answer TEXT");
        }
    }

    // Password hashing
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (Exception e) {
            return null;
        }
    }

    // Register user
    public boolean registerUser(String username,
                                String email,
                                String password,
                                String answer) {

        if (!getUsername(email).isEmpty()) return false; // already registered

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("username", username);
        values.put("email", email.toLowerCase());
        values.put("password", hashPassword(password));
        values.put("security_answer", hashPassword(answer.toLowerCase()));

        long result = db.insert("users", null, values);

        return result != -1;
    }

    // Check login credentials
    public boolean checkUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE lower(email)=? AND password=?",
                new String[]{email.toLowerCase(), hashPassword(password)}
        );

        boolean exists = cursor.getCount() > 0;

        cursor.close();

        return exists;
    }

    // Get username using email
    public String getUsername(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT username FROM users WHERE lower(email)=?",
                new String[]{email.toLowerCase()}
        );

        String username = "";

        if (cursor.moveToFirst()) {
            username = cursor.getString(0);
        }

        cursor.close();

        return username;
    }

    // Change the password if the email and security answer match
    public boolean resetPassword(String email, String answer, String newPassword) {
        ContentValues values = new ContentValues();
        values.put("password", hashPassword(newPassword));

        return getWritableDatabase().update("users", values,
                "lower(email)=? AND security_answer=?",
                new String[]{email.toLowerCase(), hashPassword(answer.toLowerCase())}) > 0;
    }

    // Returns {number of products, total quantity, total value}
    public double[] getTotals() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*), TOTAL(quantity), TOTAL(price * quantity) FROM products", null);
        c.moveToFirst();
        double[] totals = {c.getDouble(0), c.getDouble(1), c.getDouble(2)};
        c.close();
        return totals;
    }

    public java.util.List<Product> getAllProducts() {
        java.util.List<Product> list = new java.util.ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, product_name, category, price, quantity, description, image FROM products ORDER BY id DESC", null);
        while (c.moveToNext()) list.add(readProduct(c));
        c.close();
        return list;
    }

    public Product getProduct(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, product_name, category, price, quantity, description, image FROM products WHERE id=?",
                new String[]{String.valueOf(id)});
        Product product = c.moveToFirst() ? readProduct(c) : null;
        c.close();
        return product;
    }

    private Product readProduct(Cursor c) {
        Product p = new Product(c.getInt(0), c.getString(1), c.getString(2),
                c.getDouble(3), c.getInt(4), c.getString(5));
        p.image = c.getString(6);
        return p;
    }

    private boolean addProductRow(String name, String category, double price, int quantity, String description) {
        return getWritableDatabase().insert("products", null,
                productValues(name, category, price, quantity, description)) != -1;
    }

    private boolean updateProductRow(int id, String name, String category, double price, int quantity, String description) {
        return getWritableDatabase().update("products",
                productValues(name, category, price, quantity, description),
                "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    private boolean deleteProductRow(int id) {
        return getWritableDatabase().delete("products", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    private ContentValues productValues(String name, String category, double price, int quantity, String description) {
        ContentValues v = new ContentValues();
        v.put("product_name", name);
        v.put("category", category);
        v.put("price", price);
        v.put("quantity", quantity);
        v.put("description", description);
        v.put("image", pendingImage);
        return v;
    }

    public String pendingImage; // picture path saved with the next product

    public boolean addProduct(String name, String category, double price, int quantity, String description) {
        boolean ok = addProductRow(name, category, price, quantity, description);
        if (ok) log("Added " + name);
        return ok;
    }

    public boolean updateProduct(int id, String name, String category, double price, int quantity, String description) {
        boolean ok = updateProductRow(id, name, category, price, quantity, description);
        if (ok) log("Updated " + name + " (quantity " + quantity + ")");
        return ok;
    }

    public boolean deleteProduct(int id) {
        Product old = getProduct(id);
        boolean ok = deleteProductRow(id);
        if (ok && old != null) log("Deleted " + old.name);
        return ok;
    }

    private void createActivityTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE activity (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "action TEXT, created_at TEXT DEFAULT (datetime('now','localtime')))");
    }

    private void log(String action) {
        ContentValues v = new ContentValues();
        v.put("action", action);
        getWritableDatabase().insert("activity", null, v);
    }

    public String getHistory() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT created_at, action FROM activity ORDER BY id DESC LIMIT 50", null);
        StringBuilder text = new StringBuilder();
        while (c.moveToNext()) text.append(c.getString(0)).append("\n").append(c.getString(1)).append("\n\n");
        c.close();
        return text.length() == 0 ? "No activity yet." : text.toString();
    }

    public void updateUser(String email, String column, String value) {
        ContentValues v = new ContentValues();
        v.put(column, value);
        getWritableDatabase().update("users", v, "lower(email)=?", new String[]{email.toLowerCase()});
    }

    public void changePassword(String email, String password) {
        updateUser(email, "password", hashPassword(password));
    }

    public String getPhoto(String email) {
        Cursor c = getReadableDatabase().rawQuery("SELECT photo FROM users WHERE lower(email)=?",
                new String[]{email.toLowerCase()});
        String path = c.moveToFirst() ? c.getString(0) : null;
        c.close();
        return path;
    }
}
