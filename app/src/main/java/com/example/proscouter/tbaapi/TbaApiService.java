package com.example.proscouter.tbaapi;

import com.example.proscouter.constants.ResourceConstants;
import com.example.proscouter.tbaapi.types.District;
import com.example.proscouter.tbaapi.types.TbaEvent;
import com.example.proscouter.tbaapi.types.TbaEventRankings;
import com.example.proscouter.tbaapi.types.TbaMatch;
import com.example.proscouter.tbaapi.types.TbaTeam;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;

public interface TbaApiService {
    static TbaApiService buildService() {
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

    @GET("events/{year}")
    CompletableFuture<List<TbaEvent>> getEvents(
            @Path("year") int year,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("events/{year}/simple")
    CompletableFuture<List<TbaEvent>> getEventsSimple(
            @Path("year") int year,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("team/{teamKey}/events/{year}")
    CompletableFuture<List<TbaEvent>> getTeamEvents(
            @Path("teamKey") String teamKey,
            @Path("year") int year,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("event/{eventKey}")
    CompletableFuture<TbaEvent> getEvent(
            @Path("eventKey") String eventKey,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("event/{eventKey}/teams")
    CompletableFuture<List<TbaTeam>> getEventTeams(
            @Path("eventKey") String eventKey,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("event/{eventKey}/matches")
    CompletableFuture<List<TbaMatch>> getEventMatches(
            @Path("eventKey") String eventKey,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("event/{eventKey}/rankings")
    CompletableFuture<TbaEventRankings> getEventRankings(
            @Path("eventKey") String eventKey,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("team/{teamKey}")
    CompletableFuture<TbaTeam> getTeam(
            @Path("teamKey") String teamKey,
            @Header("X-TBA-Auth-Key") String authKey
    );

    @GET("team/{teamKey}/event/{eventKey}/matches")
    CompletableFuture<List<TbaMatch>> getTeamEventMatches(
            @Path("teamKey") String teamKey,
            @Path("eventKey") String eventKey,
            @Header("X-TBA-Auth-Key") String authKey
    );
}
