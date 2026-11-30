package com.creus_torres.siliconluxury.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente Singleton de Retrofit para comunicarse con el backend PHP.
 */
public class RetrofitClient {

    /**
     * CAMBIAR AQUÍ LA IP DEL SERVIDOR:
     * - Emulador Android contra XAMPP en este mismo PC: "http://10.0.2.2/freshmarket_api/"
     * - Servidor de tu compañero en red local (ej.): "http://192.168.1.50/freshmarket_api/"
     * Nota: mantener siempre la barra final '/'.
     */
    public static final String BASE_URL = "http://10.0.2.2/freshmarket_api/";

    private static Retrofit retrofit;
    private static ApiService apiService;

    private RetrofitClient() {
    }

    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static synchronized ApiService getApiService() {
        if (apiService == null) {
            apiService = getClient().create(ApiService.class);
        }
        return apiService;
    }
}
