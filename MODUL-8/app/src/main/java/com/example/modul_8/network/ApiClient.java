package com.example.modul_8.network;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
public final class ApiClient {
    // IP LAN komputer untuk HP pada Wi-Fi yang sama. Emulator: http://10.0.2.2:3000/
    public static final String BASE_URL = "http://192.168.1.11:3000/";
    private ApiClient() { }
    public static ApiService create() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS).callTimeout(20, TimeUnit.SECONDS).build();
        return new Retrofit.Builder().baseUrl(BASE_URL).client(client)
                .addConverterFactory(GsonConverterFactory.create()).build().create(ApiService.class);
    }
}
