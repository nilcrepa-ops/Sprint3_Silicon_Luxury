package com.creus_torres.siliconluxury.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Cuerpo JSON enviado en la petición POST crear_pedido.php.
 */
public class PedidoRequest {

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    @SerializedName("direccion")
    private String direccion;

    @SerializedName("total")
    private double total;

    @SerializedName("lineas")
    private List<LineaPedido> lineas;

    public PedidoRequest() {
    }

    public PedidoRequest(String clienteNombre, String direccion, double total, List<LineaPedido> lineas) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        this.lineas = lineas;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaPedido> lineas) {
        this.lineas = lineas;
    }
}
