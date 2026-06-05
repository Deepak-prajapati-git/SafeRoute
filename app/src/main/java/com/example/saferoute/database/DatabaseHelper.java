package com.example.saferoute.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.saferoute.models.Hazard;
import com.example.saferoute.models.SavedRoute;
import com.example.saferoute.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SafeRoute.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";

    // Hazards Table
    private static final String TABLE_HAZARDS = "hazards";
    private static final String COLUMN_HAZARD_ID = "id";
    private static final String COLUMN_HAZARD_TYPE = "type";
    private static final String COLUMN_HAZARD_DESC = "description";
    private static final String COLUMN_HAZARD_LAT = "latitude";
    private static final String COLUMN_HAZARD_LNG = "longitude";
    private static final String COLUMN_HAZARD_IMAGE = "imagePath";
    private static final String COLUMN_HAZARD_TIME = "timestamp";

    // Saved Routes Table
    private static final String TABLE_ROUTES = "saved_routes";
    private static final String COLUMN_ROUTE_ID = "id";
    private static final String COLUMN_ROUTE_NAME = "routeName";
    private static final String COLUMN_ROUTE_START_LAT = "startLat";
    private static final String COLUMN_ROUTE_START_LNG = "startLng";
    private static final String COLUMN_ROUTE_END_LAT = "endLat";
    private static final String COLUMN_ROUTE_END_LNG = "endLng";
    private static final String COLUMN_ROUTE_SCORE = "safetyScore";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_HAZARDS_TABLE = "CREATE TABLE " + TABLE_HAZARDS + "("
                + COLUMN_HAZARD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_HAZARD_TYPE + " TEXT,"
                + COLUMN_HAZARD_DESC + " TEXT,"
                + COLUMN_HAZARD_LAT + " REAL,"
                + COLUMN_HAZARD_LNG + " REAL,"
                + COLUMN_HAZARD_IMAGE + " TEXT,"
                + COLUMN_HAZARD_TIME + " INTEGER" + ")";
        db.execSQL(CREATE_HAZARDS_TABLE);

        String CREATE_ROUTES_TABLE = "CREATE TABLE " + TABLE_ROUTES + "("
                + COLUMN_ROUTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ROUTE_NAME + " TEXT,"
                + COLUMN_ROUTE_START_LAT + " REAL,"
                + COLUMN_ROUTE_START_LNG + " REAL,"
                + COLUMN_ROUTE_END_LAT + " REAL,"
                + COLUMN_ROUTE_END_LNG + " REAL,"
                + COLUMN_ROUTE_SCORE + " REAL" + ")";
        db.execSQL(CREATE_ROUTES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HAZARDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROUTES);
        onCreate(db);
    }

    // User Methods
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        return db.insert(TABLE_USERS, null, values);
    }

    public User checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USER_EMAIL + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            User user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD))
            );
            cursor.close();
            return user;
        }
        return null;
    }

    // Hazard Methods
    public long addHazard(Hazard hazard) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HAZARD_TYPE, hazard.getType());
        values.put(COLUMN_HAZARD_DESC, hazard.getDescription());
        values.put(COLUMN_HAZARD_LAT, hazard.getLatitude());
        values.put(COLUMN_HAZARD_LNG, hazard.getLongitude());
        values.put(COLUMN_HAZARD_IMAGE, hazard.getImagePath());
        values.put(COLUMN_HAZARD_TIME, hazard.getTimestamp());
        return db.insert(TABLE_HAZARDS, null, values);
    }

    public List<Hazard> getAllHazards() {
        List<Hazard> hazardList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HAZARDS, null);
        if (cursor.moveToFirst()) {
            do {
                Hazard hazard = new Hazard(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_DESC)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_LNG)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_IMAGE)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HAZARD_TIME))
                );
                hazardList.add(hazard);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return hazardList;
    }

    // Route Methods
    public long addRoute(SavedRoute route) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROUTE_NAME, route.getRouteName());
        values.put(COLUMN_ROUTE_START_LAT, route.getStartLat());
        values.put(COLUMN_ROUTE_START_LNG, route.getStartLng());
        values.put(COLUMN_ROUTE_END_LAT, route.getEndLat());
        values.put(COLUMN_ROUTE_END_LNG, route.getEndLng());
        values.put(COLUMN_ROUTE_SCORE, route.getSafetyScore());
        return db.insert(TABLE_ROUTES, null, values);
    }

    public List<SavedRoute> getAllRoutes() {
        List<SavedRoute> routeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ROUTES, null);
        if (cursor.moveToFirst()) {
            do {
                SavedRoute route = new SavedRoute(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_NAME)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_START_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_START_LNG)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_END_LAT)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_END_LNG)),
                        cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_ROUTE_SCORE))
                );
                routeList.add(route);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return routeList;
    }
}
