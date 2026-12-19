package com.example.proscouter.models;

public class EndgameData {
    private String climbStatus;
    private boolean parked;
    private int climbTimeSeconds;
    private String notes;

    public EndgameData() {}

    public EndgameData(String climbStatus, boolean parked, int climbTimeSeconds, String notes) {
        this.climbStatus = climbStatus;
        this.parked = parked;
        this.climbTimeSeconds = climbTimeSeconds;
        this.notes = notes;
    }

    public String getClimbStatus() { return climbStatus; }
    public void setClimbStatus(String climbStatus) { this.climbStatus = climbStatus; }

    public boolean isParked() { return parked; }
    public void setParked(boolean parked) { this.parked = parked; }

    public int getClimbTimeSeconds() { return climbTimeSeconds; }
    public void setClimbTimeSeconds(int climbTimeSeconds) { this.climbTimeSeconds = climbTimeSeconds; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
