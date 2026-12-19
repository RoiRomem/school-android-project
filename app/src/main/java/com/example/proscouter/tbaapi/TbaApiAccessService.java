package com.example.proscouter.tbaapi;

import android.util.Log;

import com.example.proscouter.constants.KeyConstants;
import com.example.proscouter.tbaapi.types.District;
import com.example.proscouter.tbaapi.types.TbaEvent;
import com.example.proscouter.tbaapi.types.TbaEventRankings;
import com.example.proscouter.tbaapi.types.TbaMatch;
import com.example.proscouter.tbaapi.types.TbaTeam;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class TbaApiAccessService {
    private static final String TAG = "TBA";
    private static TbaApiAccessService _instance;
    private final TbaApiService tbaApiService;

    private TbaApiAccessService() {
        tbaApiService = TbaApiService.buildService();
    }

    public static TbaApiAccessService getInstance() {
        if (_instance == null) {
            _instance = new TbaApiAccessService();
        }
        return _instance;
    }

    private <T> void enqueue(CompletableFuture<T> future, String label, Consumer<T> onSuccess) {
        future.thenAccept(data -> {
            if (data != null) {
                onSuccess.accept(data);
            } else {
                Log.w(TAG, "Error: " + label + " data came as null");
            }
        }).exceptionally(throwable -> {
            Log.e(TAG, "Error fetching " + label + ": "
                    + (throwable != null ? throwable.getMessage() : "unknown"));
            return null;
        });
    }

    public void fetchDistricts(int year, Consumer<List<District>> districtLambda) {
        enqueue(tbaApiService.getDistricts(year, KeyConstants.TBA_API_KEY), "districts", districtLambda);
    }

    public void fetchEvents(int year, Consumer<List<TbaEvent>> eventsLambda) {
        enqueue(tbaApiService.getEvents(year, KeyConstants.TBA_API_KEY), "events", eventsLambda);
    }

    public void fetchEventsSimple(int year, Consumer<List<TbaEvent>> eventsLambda) {
        enqueue(tbaApiService.getEventsSimple(year, KeyConstants.TBA_API_KEY), "events/simple", eventsLambda);
    }

    public void fetchTeamEvents(String teamKey, int year, Consumer<List<TbaEvent>> eventsLambda) {
        enqueue(tbaApiService.getTeamEvents(teamKey, year, KeyConstants.TBA_API_KEY), "team events", eventsLambda);
    }

    public void fetchEvent(String eventKey, Consumer<TbaEvent> eventLambda) {
        enqueue(tbaApiService.getEvent(eventKey, KeyConstants.TBA_API_KEY), "event", eventLambda);
    }

    public void fetchEventTeams(String eventKey, Consumer<List<TbaTeam>> teamsLambda) {
        enqueue(tbaApiService.getEventTeams(eventKey, KeyConstants.TBA_API_KEY), "event teams", teamsLambda);
    }

    public void fetchEventMatches(String eventKey, Consumer<List<TbaMatch>> matchesLambda) {
        enqueue(tbaApiService.getEventMatches(eventKey, KeyConstants.TBA_API_KEY), "event matches", matchesLambda);
    }

    public void fetchEventRankings(String eventKey, Consumer<TbaEventRankings> rankingsLambda) {
        enqueue(tbaApiService.getEventRankings(eventKey, KeyConstants.TBA_API_KEY), "event rankings", rankingsLambda);
    }

    public void fetchTeam(String teamKey, Consumer<TbaTeam> teamLambda) {
        enqueue(tbaApiService.getTeam(teamKey, KeyConstants.TBA_API_KEY), "team", teamLambda);
    }

    public void fetchTeamEventMatches(String teamKey, String eventKey, Consumer<List<TbaMatch>> matchesLambda) {
        enqueue(tbaApiService.getTeamEventMatches(teamKey, eventKey, KeyConstants.TBA_API_KEY), "team event matches", matchesLambda);
    }
}
