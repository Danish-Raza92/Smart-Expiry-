package com.example.smartexpiry;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smartexpiry.db";
    private static final int DATABASE_VERSION = 2;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";

    // Items table
    private static final String TABLE_ITEMS = "items";
    private static final String COL_ITEM_ID = "id";
    private static final String COL_ITEM_USER_EMAIL = "user_email";
    private static final String COL_ITEM_NAME = "name";
    private static final String COL_ITEM_CATEGORY = "category";
    private static final String COL_ITEM_EXPIRY_DATE = "expiry_date";
    private static final String COL_ITEM_QUANTITY = "quantity";
    private static final String COL_ITEM_BARCODE = "barcode";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_EMAIL + " TEXT UNIQUE, " +
                COL_USER_PASSWORD + " TEXT)";

        String createItemsTable = "CREATE TABLE " + TABLE_ITEMS + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_USER_EMAIL + " TEXT, " +
                COL_ITEM_NAME + " TEXT, " +
                COL_ITEM_CATEGORY + " TEXT, " +
                COL_ITEM_EXPIRY_DATE + " TEXT, " +
                COL_ITEM_QUANTITY + " INTEGER, " +
                COL_ITEM_BARCODE + " TEXT)";

        db.execSQL(createUsersTable);
        db.execSQL(createItemsTable);

        // Insert initial default sample user & sample items
        insertDefaultData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    private void insertDefaultData(SQLiteDatabase db) {
        // Default user
        ContentValues userValues = new ContentValues();
        userValues.put(COL_USER_NAME, "John Doe");
        userValues.put(COL_USER_EMAIL, "johndoe@example.com");
        userValues.put(COL_USER_PASSWORD, "password123");
        db.insert(TABLE_USERS, null, userValues);

        // Sample items for default user
        LocalDate today = LocalDate.now();

        // Item 1: Fresh Milk (Expires in 20 days)
        insertItemDirect(db, "johndoe@example.com", "Fresh Milk (1L)", "Food & Grocery", today.plusDays(20).toString(), 2, "8901001");

        // Item 2: Paracetamol (Expires in 3 days)
        insertItemDirect(db, "johndoe@example.com", "Paracetamol 500mg", "Medicines & Health", today.plusDays(3).toString(), 1, "8901002");

        // Item 3: Greek Yogurt (Expired 2 days ago)
        insertItemDirect(db, "johndoe@example.com", "Greek Yogurt (500g)", "Food & Grocery", today.minusDays(2).toString(), 1, "8901003");
    }

    private void insertItemDirect(SQLiteDatabase db, String email, String name, String category, String date, int qty, String barcode) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ITEM_USER_EMAIL, email.toLowerCase());
        cv.put(COL_ITEM_NAME, name);
        cv.put(COL_ITEM_CATEGORY, category);
        cv.put(COL_ITEM_EXPIRY_DATE, date);
        cv.put(COL_ITEM_QUANTITY, qty);
        cv.put(COL_ITEM_BARCODE, barcode);
        db.insert(TABLE_ITEMS, null, cv);
    }

    // User Methods
    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, user.getName());
        cv.put(COL_USER_EMAIL, user.getEmail().toLowerCase());
        cv.put(COL_USER_PASSWORD, user.getPassword());
        long result = db.insert(TABLE_USERS, null, cv);
        return result != -1;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email.toLowerCase(), password}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME));
            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL));
            cursor.close();
            return new User(id, name, userEmail, password);
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_USER_EMAIL + "=?",
                new String[]{email.toLowerCase()}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME));
            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL));
            String password = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD));
            cursor.close();
            return new User(id, name, userEmail, password);
        }
        if (cursor != null) cursor.close();
        return new User(1, "User", email, "");
    }

    // Item Methods
    public boolean addItem(ExpiryItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ITEM_USER_EMAIL, item.getUserEmail().toLowerCase());
        cv.put(COL_ITEM_NAME, item.getName());
        cv.put(COL_ITEM_CATEGORY, item.getCategory());
        cv.put(COL_ITEM_EXPIRY_DATE, item.getExpiryDate());
        cv.put(COL_ITEM_QUANTITY, item.getQuantity());
        cv.put(COL_ITEM_BARCODE, item.getBarcode());
        long res = db.insert(TABLE_ITEMS, null, cv);
        return res != -1;
    }

    public List<ExpiryItem> getItemsForUser(String userEmail) {
        List<ExpiryItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS, null,
                COL_ITEM_USER_EMAIL + "=?",
                new String[]{userEmail.toLowerCase()}, null, null, COL_ITEM_EXPIRY_DATE + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ITEM_ID));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_USER_EMAIL));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_NAME));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_EXPIRY_DATE));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ITEM_QUANTITY));
                String barcode = "";
                int barcodeCol = cursor.getColumnIndex(COL_ITEM_BARCODE);
                if (barcodeCol != -1) {
                    barcode = cursor.getString(barcodeCol);
                }
                list.add(new ExpiryItem(id, email, name, category, date, qty, barcode));
            } while (cursor.moveToNext());
            cursor.close();
        }
        if (cursor != null && !cursor.isClosed()) cursor.close();
        return list;
    }

    public ExpiryItem findItemByQuery(String userEmail, String query) {
        if (query == null || query.trim().isEmpty()) return null;
        String q = query.trim().toLowerCase();
        List<ExpiryItem> items = getItemsForUser(userEmail);

        // 1. Match by Exact ID or Barcode
        for (ExpiryItem item : items) {
            if (String.valueOf(item.getId()).equalsIgnoreCase(q) ||
                    item.getBarcode().equalsIgnoreCase(q)) {
                return item;
            }
        }

        // 2. Match by Name substring
        for (ExpiryItem item : items) {
            if (item.getName().toLowerCase().contains(q)) {
                return item;
            }
        }

        return null;
    }

    public int getItemCountForUser(String userEmail) {
        return getItemsForUser(userEmail).size();
    }
}
