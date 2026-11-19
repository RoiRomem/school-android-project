package com.example.proscouter.tbaapi;

import android.util.Log;

import com.example.proscouter.tbaapi.types.District;
import com.example.proscouter.constants.KeyConstants;

import java.util.List;
import java.util.function.Consumer;

public class TbaApiAccessService {
    private static TbaApiAccessService _instance;
    private TbaApiService tbaApiService;

    private TbaApiAccessService() {
        tbaApiService = TbaApiService.buildService();
    }

    public static TbaApiAccessService getInstance() {
        if (_instance == null) {
            _instance = new TbaApiAccessService();
        }
        return _instance;
    }

    public void fetchDistricts(int year, Consumer<List<District>> districtLambda) {
        tbaApiService.getDistricts(year, KeyConstants.TBA_API_KEY)
                .thenAccept(d -> {
                    if (d != null) {
                        districtLambda.accept(d);
                    } else {
                        Log.w("TBA", "Error data came as null");
                    }
                })
                .exceptionally(throwable -> {
                    Log.e("TBA", "Error fetching districts: " + (throwable != null ? throwable.getMessage() : "unknown"));
                    return null;
                });
    }
}
