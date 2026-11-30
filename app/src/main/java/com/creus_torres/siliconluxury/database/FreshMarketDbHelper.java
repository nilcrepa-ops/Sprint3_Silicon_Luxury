package com.creus_torres.siliconluxury.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Gestor de la base de datos local SQLite (carrito_local y favoritos_local).
 */
public class FreshMarketDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "freshmarket_local.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_CARRITO = "carrito_local";
    public static final String COL_CARRITO_ID_LOCAL = "id_local";
    public static final String COL_CARRITO_PRODUCTO_ID = "producto_id";
    public static final String COL_CARRITO_NOMBRE = "nombre";
    public static final String COL_CARRITO_PRECIO = "precio";
    public static final String COL_CARRITO_CANTIDAD = "cantidad";
    public static final String COL_CARRITO_IMAGEN_URL = "imagen_url";

    public static final String TABLE_FAVORITOS = "favoritos_local";
    public static final String COL_FAV_PRODUCTO_ID = "producto_id";
    public static final String COL_FAV_NOMBRE = "nombre";
    public static final String COL_FAV_PRECIO = "precio";
    public static final String COL_FAV_CATEGORIA = "categoria";
    public static final String COL_FAV_IMAGEN_URL = "imagen_url";

    private static final String SQL_CREATE_CARRITO =
            "CREATE TABLE " + TABLE_CARRITO + " ("
                    + COL_CARRITO_ID_LOCAL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_CARRITO_PRODUCTO_ID + " INTEGER UNIQUE, "
                    + COL_CARRITO_NOMBRE + " TEXT, "
                    + COL_CARRITO_PRECIO + " REAL, "
                    + COL_CARRITO_CANTIDAD + " INTEGER, "
                    + COL_CARRITO_IMAGEN_URL + " TEXT)";

    private static final String SQL_CREATE_FAVORITOS =
            "CREATE TABLE " + TABLE_FAVORITOS + " ("
                    + COL_FAV_PRODUCTO_ID + " INTEGER PRIMARY KEY, "
                    + COL_FAV_NOMBRE + " TEXT, "
                    + COL_FAV_PRECIO + " REAL, "
                    + COL_FAV_CATEGORIA + " TEXT, "
                    + COL_FAV_IMAGEN_URL + " TEXT)";

    public FreshMarketDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CARRITO);
        db.execSQL(SQL_CREATE_FAVORITOS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARRITO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITOS);
        onCreate(db);
    }
}
