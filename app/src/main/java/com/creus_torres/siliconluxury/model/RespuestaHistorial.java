package com.creus_torres.siliconluxury.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Respuesta JSON del endpoint GET historial_pedidos.php.
 */
public class RespuestaHistorial {

    @SerializedName("estado")
    private String estado;

    @SerializedName("pedidos")
    private List<Pedido> pedidos;

    @SerializedName("mensaje")
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
