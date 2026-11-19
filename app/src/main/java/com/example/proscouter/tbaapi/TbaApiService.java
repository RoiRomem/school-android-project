package com.example.proscouter.tbaapi;

import com.example.proscouter.tbaapi.types.District;
import com.example.proscouter.constants.ResourceConstants;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;

public interface TbaApiService {
    public static TbaApiService buildService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ResourceConstants.API_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(TbaApiService.class);
    }

    @GET("districts/{year}")
    CompletableFuture<List<District>> getDistricts(
            @Path("year") int year,
            @Header("X-TBA-Auth-Key") String authKey
    );
}