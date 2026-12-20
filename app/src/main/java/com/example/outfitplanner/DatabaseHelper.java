
package com.example.outfitplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "OutfitPlanner.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE clothes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT, category TEXT, color TEXT, image TEXT)");

        db.execSQL("CREATE TABLE outfits (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "occasion TEXT, top TEXT, bottom TEXT, shoes TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        // Keep existing user data during upgrades.
        // Add future database migrations here.
    }

    // ADD NEW CLOTHING
    public boolean addClothing(String name, String category,
                               String color, String image) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("category", category);
        values.put("color", color);
        values.put("image", image);

        return db.insert("clothes", null, values) != -1;
    }

    // GET CLOTHES BY CATEGORY
    public ArrayList<String> getClothes(String category) {

        ArrayList<String> list = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name FROM clothes WHERE category=? ORDER BY id DESC",
                new String[]{category}
        );

        while (cursor.moveToNext()) {
            list.add(cursor.getString(0));
        }

        cursor.close();

        return list;
    }

    // GET ALL CLOTHES
    public ArrayList<String> getAllClothes() {

        ArrayList<String> list = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name, category, color FROM clothes ORDER BY id DESC",
                null
        );

        while (cursor.moveToNext()) {

            String item = cursor.getString(0) +
                    "  •  " + cursor.getString(1) +
                    "  •  " + cursor.getString(2);

            list.add(item);
        }

        cursor.close();

        return list;
    }

    // GET CLOTHING NAME AND COLOR FOR SMART MATCHING
    public ArrayList<String[]> getClothingDetails(String category) {

        ArrayList<String[]> list = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT name, color FROM clothes WHERE category=? ORDER BY id DESC",
                new String[]{category}
        );

        while (cursor.moveToNext()) {

            list.add(new String[]{
                    cursor.getString(0),
                    cursor.getString(1)
            });
        }

        cursor.close();

        return list;
    }

    // SAVE OUTFIT
    public boolean saveOutfit(String occasion, String top,
                              String bottom, String shoes) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("occasion", occasion);
        values.put("top", top);
        values.put("bottom", bottom);
        values.put("shoes", shoes);

        return db.insert("outfits", null, values) != -1;
    }

    // GET ALL SAVED OUTFITS
    public ArrayList<String> getAllOutfits() {

        ArrayList<String> list = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT occasion, top, bottom, shoes FROM outfits ORDER BY id DESC",
                null
        );

        while (cursor.moveToNext()) {

            String outfit = "Occasion: " + cursor.getString(0) +
                    "\nTop: " + cursor.getString(1) +
                    "\nBottom: " + cursor.getString(2) +
                    "\nShoes: " + cursor.getString(3);

            list.add(outfit);
        }

        cursor.close();

        return list;
    }
}
