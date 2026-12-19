package com.example.proscouter.models;

import com.google.firebase.Timestamp;

public class ScoutingEntry {
    private String entryId;
    private int teamNumber;
    private String matchId;
    private int robotTeamNumber;
    private String scouterId;
    private AutoData autoData;
    private TeleopData teleopData;
    private EndgameData endgameData;
    private String notes;
    private Timestamp timestamp;

    public ScoutingEntry() {}

    public ScoutingEntry(String entryId, int teamNumber, String matchId, int robotTeamNumber,
                         String scouterId, AutoData autoData, TeleopData teleopData,
                         EndgameData endgameData, String notes, Timestamp timestamp) {
        this.entryId = entryId;
        this.teamNumber = teamNumber;
        this.matchId = matchId;
        this.robotTeamNumber = robotTeamNumber;
        this.scouterId = scouterId;
        this.autoData = autoData;
        this.teleopData = teleopData;
        this.endgameData = endgameData;
        this.notes = notes;
        this.timestamp = timestamp;
    }

    public String getEntryId() { return entryId; }
    public void setEntryId(String entryId) { this.entryId = entryId; }

    public int getTeamNumber() { return teamNumber; }
    public void setTeamNumber(int teamNumber) { this.teamNumber = teamNumber; }

    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public int getRobotTeamNumber() { return robotTeamNumber; }
    public void setRobotTeamNumber(int robotTeamNumber) { this.robotTeamNumber = robotTeamNumber; }

    public String getScouterId() { return scouterId; }
    public void setScouterId(String scouterId) { this.scouterId = scouterId; }

    public AutoData getAutoData() { return autoData; }
    public void setAutoData(AutoData autoData) { this.autoData = autoData; }

    public TeleopData getTeleopData() { return teleopData; }
    public void setTeleopData(TeleopData teleopData) { this.teleopData = teleopData; }

    public EndgameData getEndgameData() { return endgameData; }
    public void setEndgameData(EndgameData endgameData) { this.endgameData = endgameData; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
