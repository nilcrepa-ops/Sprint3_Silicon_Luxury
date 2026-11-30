package com.creus_torres.siliconluxury.model;

import com.google.gson.annotations.SerializedName;

/**
 * Respuesta JSON del endpoint POST crear_pedido.php.
 */
public class RespuestaPedido {

    @SerializedName("estado")
    private String estado;

    @SerializedName("pedido_id")
    private int pedidoId;

    @SerializedName("mensaje")
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(int pedidoId) {
        this.pedidoId = pedidoId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
