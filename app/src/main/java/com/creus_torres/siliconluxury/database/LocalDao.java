package com.creus_torres.siliconluxury.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.creus_torres.siliconluxury.model.ItemCarrito;
import com.creus_torres.siliconluxury.model.Producto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Objeto de acceso a datos (DAO) para las tablas locales carrito_local y favoritos_local.
 */
public class LocalDao {

    private final FreshMarketDbHelper dbHelper;

    public LocalDao(Context context) {
        this.dbHelper = new FreshMarketDbHelper(context.getApplicationContext());
    }

    /**
     * Inserta un producto en el carrito local o suma la cantidad si ya existe.
     */
    public void agregarOActualizarCarrito(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) {
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            int cantidadActual = obtenerCantidadEnCarrito(db, producto.getId());
            ContentValues values = new ContentValues();
            values.put(FreshMarketDbHelper.COL_CARRITO_NOMBRE, producto.getNombre());
            values.put(FreshMarketDbHelper.COL_CARRITO_PRECIO, producto.getPrecio());
            values.put(FreshMarketDbHelper.COL_CARRITO_IMAGEN_URL, producto.getImagenUrl());

            if (cantidadActual >= 0) {
                values.put(FreshMarketDbHelper.COL_CARRITO_CANTIDAD, cantidadActual + cantidad);
                db.update(
                        FreshMarketDbHelper.TABLE_CARRITO,
                        values,
                        FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID + " = ?",
                        new String[]{String.valueOf(producto.getId())}
                );
            } else {
                values.put(FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID, producto.getId());
                values.put(FreshMarketDbHelper.COL_CARRITO_CANTIDAD, cantidad);
                db.insert(FreshMarketDbHelper.TABLE_CARRITO, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private int obtenerCantidadEnCarrito(SQLiteDatabase db, int productoId) {
        String[] columns = {FreshMarketDbHelper.COL_CARRITO_CANTIDAD};
        String selection = FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID + " = ?";
        String[] selectionArgs = {String.valueOf(productoId)};

        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_CARRITO,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return -1;
    }

    /**
     * Devuelve todos los artículos actualmente almacenados en el carrito local.
     */
    public List<ItemCarrito> obtenerCarrito() {
        List<ItemCarrito> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columns = {
                FreshMarketDbHelper.COL_CARRITO_ID_LOCAL,
                FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID,
                FreshMarketDbHelper.COL_CARRITO_NOMBRE,
                FreshMarketDbHelper.COL_CARRITO_PRECIO,
                FreshMarketDbHelper.COL_CARRITO_CANTIDAD,
                FreshMarketDbHelper.COL_CARRITO_IMAGEN_URL
        };

        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_CARRITO,
                columns,
                null,
                null,
                null,
                null,
                FreshMarketDbHelper.COL_CARRITO_ID_LOCAL + " ASC"
        )) {
            int idxIdLocal = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CARRITO_ID_LOCAL);
            int idxProductoId = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID);
            int idxNombre = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CARRITO_NOMBRE);
            int idxPrecio = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CARRITO_PRECIO);
            int idxCantidad = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CARRITO_CANTIDAD);
            int idxImagenUrl = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CARRITO_IMAGEN_URL);

            while (cursor.moveToNext()) {
                ItemCarrito item = new ItemCarrito(
                        cursor.getInt(idxIdLocal),
                        cursor.getInt(idxProductoId),
                        cursor.getString(idxNombre),
                        cursor.getDouble(idxPrecio),
                        cursor.getInt(idxCantidad),
                        cursor.getString(idxImagenUrl)
                );
                lista.add(item);
            }
        }
        return lista;
    }

    /**
     * Actualiza la cantidad de un producto en el carrito o lo elimina si la nueva cantidad es <= 0.
     */
    public void actualizarCantidad(int productoId, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarDelCarrito(productoId);
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FreshMarketDbHelper.COL_CARRITO_CANTIDAD, nuevaCantidad);
        db.update(
                FreshMarketDbHelper.TABLE_CARRITO,
                values,
                FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    /**
     * Elimina un producto concreto del carrito local.
     */
    public void eliminarDelCarrito(int productoId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                FreshMarketDbHelper.TABLE_CARRITO,
                FreshMarketDbHelper.COL_CARRITO_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    /**
     * Elimina todos los artículos del carrito local (usado tras confirmar el pedido).
     */
    public void vaciarCarrito() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(FreshMarketDbHelper.TABLE_CARRITO, null, null);
    }

    /**
     * Devuelve la suma total de unidades en el carrito para el badge del menú inferior.
     */
    public int obtenerTotalArticulosCarrito() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT COALESCE(SUM(" + FreshMarketDbHelper.COL_CARRITO_CANTIDAD + "), 0) FROM "
                + FreshMarketDbHelper.TABLE_CARRITO;
        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    /**
     * Comprueba si un producto está marcado como favorito en la base de datos local.
     */
    public boolean esFavorito(int productoId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {FreshMarketDbHelper.COL_FAV_PRODUCTO_ID};
        String selection = FreshMarketDbHelper.COL_FAV_PRODUCTO_ID + " = ?";
        String[] selectionArgs = {String.valueOf(productoId)};

        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null,
                "1"
        )) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Devuelve el conjunto de IDs de productos marcados como favoritos.
     */
    public Set<Integer> obtenerIdsFavoritos() {
        Set<Integer> ids = new HashSet<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {FreshMarketDbHelper.COL_FAV_PRODUCTO_ID};

        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                columns,
                null,
                null,
                null,
                null,
                null
        )) {
            while (cursor.moveToNext()) {
                ids.add(cursor.getInt(0));
            }
        }
        return ids;
    }

    /**
     * Añade o elimina un producto de favoritos y devuelve true si queda guardado como favorito.
     */
    public boolean toggleFavorito(Producto producto) {
        if (producto == null) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            boolean yaEsFavorito = existeFavorito(db, producto.getId());
            if (yaEsFavorito) {
                db.delete(
                        FreshMarketDbHelper.TABLE_FAVORITOS,
                        FreshMarketDbHelper.COL_FAV_PRODUCTO_ID + " = ?",
                        new String[]{String.valueOf(producto.getId())}
                );
                db.setTransactionSuccessful();
                return false;
            } else {
                ContentValues values = new ContentValues();
                values.put(FreshMarketDbHelper.COL_FAV_PRODUCTO_ID, producto.getId());
                values.put(FreshMarketDbHelper.COL_FAV_NOMBRE, producto.getNombre());
                values.put(FreshMarketDbHelper.COL_FAV_PRECIO, producto.getPrecio());
                values.put(FreshMarketDbHelper.COL_FAV_CATEGORIA, producto.getCategoria());
                values.put(FreshMarketDbHelper.COL_FAV_IMAGEN_URL, producto.getImagenUrl());
                db.insert(FreshMarketDbHelper.TABLE_FAVORITOS, null, values);
                db.setTransactionSuccessful();
                return true;
            }
        } finally {
            db.endTransaction();
        }
    }

    private boolean existeFavorito(SQLiteDatabase db, int productoId) {
        String[] columns = {FreshMarketDbHelper.COL_FAV_PRODUCTO_ID};
        String selection = FreshMarketDbHelper.COL_FAV_PRODUCTO_ID + " = ?";
        String[] selectionArgs = {String.valueOf(productoId)};

        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null,
                "1"
        )) {
            return cursor.moveToFirst();
        }
    }

    /**
     * Devuelve la lista de productos guardados en favoritos para mostrarlos offline.
     */
    public List<Producto> obtenerFavoritos() {
        List<Producto> favoritos = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columns = {
                FreshMarketDbHelper.COL_FAV_PRODUCTO_ID,
                FreshMarketDbHelper.COL_FAV_NOMBRE,
                FreshMarketDbHelper.COL_FAV_PRECIO,
                FreshMarketDbHelper.COL_FAV_CATEGORIA,
                FreshMarketDbHelper.COL_FAV_IMAGEN_URL
        };

        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                columns,
                null,
                null,
                null,
                null,
                FreshMarketDbHelper.COL_FAV_NOMBRE + " ASC"
        )) {
            int idxId = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_PRODUCTO_ID);
            int idxNombre = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_NOMBRE);
            int idxPrecio = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_PRECIO);
            int idxCategoria = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_CATEGORIA);
            int idxImagenUrl = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_IMAGEN_URL);

            while (cursor.moveToNext()) {
                Producto p = new Producto();
                p.setId(cursor.getInt(idxId));
                p.setNombre(cursor.getString(idxNombre));
                p.setPrecio(cursor.getDouble(idxPrecio));
                p.setCategoria(cursor.getString(idxCategoria));
                p.setImagenUrl(cursor.getString(idxImagenUrl));
                favoritos.add(p);
            }
        }
        return favoritos;
    }
}
