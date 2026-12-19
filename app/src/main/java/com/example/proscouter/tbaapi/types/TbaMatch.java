package com.example.proscouter.tbaapi.types;

import java.util.List;

public class TbaMatch {
    private String key;
    private String comp_level;
    private int set_number;
    private int match_number;
    private Alliances alliances;
    private String winning_alliance;
    private Long time;
    private Long predicted_time;
    private Long actual_time;
    private String event_key;

    public String getKey() { return key; }
    public String getCompLevel() { return comp_level; }
    public int getSetNumber() { return set_number; }
    public int getMatchNumber() { return match_number; }
    public Alliances getAlliances() { return alliances; }
    public String getWinningAlliance() { return winning_alliance; }
    public Long getTime() { return time; }
    public Long getPredictedTime() { return predicted_time; }
    public Long getActualTime() { return actual_time; }
    public String getEventKey() { return event_key; }

    public static class Alliances {
        private Alliance red;
        private Alliance blue;

        public Alliance getRed() { return red; }
        public Alliance getBlue() { return blue; }
    }

    public static class Alliance {
        private int score;
        private List<String> team_keys;

        public int getScore() { return score; }
        public List<String> getTeamKeys() { return team_keys; }
    }
}
