package com.creus_torres.siliconluxury.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Respuesta JSON del endpoint GET productos.php.
 */
public class RespuestaProductos {

    @SerializedName("estado")
    private String estado;

    @SerializedName("productos")
    private List<Producto> productos;

    @SerializedName("mensaje")
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
