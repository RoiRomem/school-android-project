package com.example.proscouter.models;

import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class StrategyReport {
    private String reportId;
    private List<Integer> rankings = new ArrayList<>();
    private String recommendations;
    private Timestamp createdAt;

    public StrategyReport() {}

    public StrategyReport(String reportId, List<Integer> rankings, String recommendations, Timestamp createdAt) {
        this.reportId = reportId;
        this.rankings = rankings != null ? rankings : new ArrayList<>();
        this.recommendations = recommendations;
        this.createdAt = createdAt;
    }

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }

    public List<Integer> getRankings() { return rankings; }
    public void setRankings(List<Integer> rankings) { this.rankings = rankings != null ? rankings : new ArrayList<>(); }

    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
