package com.example.proscouter.models;

public class TeleopData {
    private int gamePiecesScored;
    private int gamePiecesMissed;
    private int defenseRating;
    private boolean disabled;
    private String notes;

    public TeleopData() {}

    public TeleopData(int gamePiecesScored, int gamePiecesMissed, int defenseRating, boolean disabled, String notes) {
        this.gamePiecesScored = gamePiecesScored;
        this.gamePiecesMissed = gamePiecesMissed;
        this.defenseRating = defenseRating;
        this.disabled = disabled;
        this.notes = notes;
    }

    public int getGamePiecesScored() { return gamePiecesScored; }
    public void setGamePiecesScored(int gamePiecesScored) { this.gamePiecesScored = gamePiecesScored; }

    public int getGamePiecesMissed() { return gamePiecesMissed; }
    public void setGamePiecesMissed(int gamePiecesMissed) { this.gamePiecesMissed = gamePiecesMissed; }

    public int getDefenseRating() { return defenseRating; }
    public void setDefenseRating(int defenseRating) { this.defenseRating = defenseRating; }

    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
