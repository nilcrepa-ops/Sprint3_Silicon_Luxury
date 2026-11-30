package com.creus_torres.siliconluxury.model;

/**
 * Modelo que representa una línea almacenada en el carrito local SQLite.
 */
public class ItemCarrito {

    private int idLocal;
    private int productoId;
    private String nombre;
    private double precio;
    private int cantidad;
    private String imagenUrl;

    public ItemCarrito() {
    }

    public ItemCarrito(int idLocal, int productoId, String nombre, double precio, int cantidad, String imagenUrl) {
        this.idLocal = idLocal;
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenUrl = imagenUrl;
    }

    public int getIdLocal() {
        return idLocal;
    }

    public void setIdLocal(int idLocal) {
        this.idLocal = idLocal;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public double getSubtotal() {
        return precio * cantidad;
    }
}
