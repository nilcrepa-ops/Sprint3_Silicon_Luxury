package com.creus_torres.siliconluxury.model;

import com.google.gson.annotations.SerializedName;

/**
 * Modelo que representa una línea de producto dentro de un pedido (POST y GET).
 */
public class LineaPedido {

    @SerializedName("id")
    private Integer id;

    @SerializedName("pedido_id")
    private Integer pedidoId;

    @SerializedName("producto_id")
    private int productoId;

    @SerializedName(value = "nombre", alternate = {"producto_nombre", "nombre_producto"})
    private String nombreProducto;

    @SerializedName("cantidad")
    private int cantidad;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    public LineaPedido() {
    }

    /**
     * Constructor utilizado al enviar un pedido nuevo mediante POST crear_pedido.php.
     */
    public LineaPedido(int productoId, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Integer pedidoId) {
        this.pedidoId = pedidoId;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}
