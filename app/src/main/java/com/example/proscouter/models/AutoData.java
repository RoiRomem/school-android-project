package com.example.proscouter.models;

public class AutoData {
    private boolean leftStartingLine;
    private int gamePiecesScored;
    private int gamePiecesMissed;
    private String notes;

    public AutoData() {}

    public AutoData(boolean leftStartingLine, int gamePiecesScored, int gamePiecesMissed, String notes) {
        this.leftStartingLine = leftStartingLine;
        this.gamePiecesScored = gamePiecesScored;
        this.gamePiecesMissed = gamePiecesMissed;
        this.notes = notes;
    }

    public boolean isLeftStartingLine() { return leftStartingLine; }
    public void setLeftStartingLine(boolean leftStartingLine) { this.leftStartingLine = leftStartingLine; }

    public int getGamePiecesScored() { return gamePiecesScored; }
    public void setGamePiecesScored(int gamePiecesScored) { this.gamePiecesScored = gamePiecesScored; }

    public int getGamePiecesMissed() { return gamePiecesMissed; }
    public void setGamePiecesMissed(int gamePiecesMissed) { this.gamePiecesMissed = gamePiecesMissed; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
