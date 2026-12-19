package com.example.proscouter.models;

public class User {
    private String uid;
    private int teamNumber;
    private String displayName;
    private String role;

    public User() {}

    public User(String uid, int teamNumber, String displayName, String role) {
        this.uid = uid;
        this.teamNumber = teamNumber;
        this.displayName = displayName;
        this.role = role;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public int getTeamNumber() { return teamNumber; }
    public void setTeamNumber(int teamNumber) { this.teamNumber = teamNumber; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
