package com.creus_torres.siliconluxury.network;

import com.creus_torres.siliconluxury.model.PedidoRequest;
import com.creus_torres.siliconluxury.model.RespuestaHistorial;
import com.creus_torres.siliconluxury.model.RespuestaPedido;
import com.creus_torres.siliconluxury.model.RespuestaProductos;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Definición de los endpoints REST de la API PHP con Retrofit.
 */
public interface ApiService {

    @GET("productos.php")
    Call<RespuestaProductos> getProductos(@Query("categoria") String cat, @Query("q") String query);

    @POST("crear_pedido.php")
    Call<RespuestaPedido> crearPedido(@Body PedidoRequest pedido);

    @GET("historial_pedidos.php")
    Call<RespuestaHistorial> getHistorial();
}
