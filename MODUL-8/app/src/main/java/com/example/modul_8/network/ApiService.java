package com.example.modul_8.network;
import com.example.modul_8.model.ApiResponse;
import com.example.modul_8.model.StudentRequest;
import retrofit2.Call;
import retrofit2.http.*;
public interface ApiService {
    @GET("api/data") Call<ApiResponse> getData();
    @POST("api/data") Call<ApiResponse> sendData(@Body StudentRequest body);
    @PUT("api/data/{id}") Call<ApiResponse> updateData(@Path("id") String id, @Body StudentRequest body);
    @DELETE("api/data/{id}") Call<ApiResponse> deleteData(@Path("id") String id);
}
