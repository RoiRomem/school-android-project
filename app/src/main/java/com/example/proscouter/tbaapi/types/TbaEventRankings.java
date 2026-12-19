package com.example.proscouter.tbaapi.types;

import java.util.List;

public class TbaEventRankings {
    private List<RankingItem> rankings;

    public List<RankingItem> getRankings() { return rankings; }

    public static class RankingItem {
        private int rank;
        private String team_key;
        private int matches_played;
        private int dq;
        private Record record;
        private Double qual_average;
        private List<Double> sort_orders;

        public int getRank() { return rank; }
        public String getTeamKey() { return team_key; }
        public int getMatchesPlayed() { return matches_played; }
        public int getDq() { return dq; }
        public Record getRecord() { return record; }
        public Double getQualAverage() { return qual_average; }
        public List<Double> getSortOrders() { return sort_orders; }
    }

    public static class Record {
        private int wins;
        private int losses;
        private int ties;

        public int getWins() { return wins; }
        public int getLosses() { return losses; }
        public int getTies() { return ties; }
    }
}
