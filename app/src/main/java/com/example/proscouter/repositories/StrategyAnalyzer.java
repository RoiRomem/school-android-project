package com.example.proscouter.repositories;

import com.example.proscouter.models.ScoutingEntry;

import java.util.List;

public class StrategyAnalyzer {

    public static class RobotStats {
        public final int robotTeamNumber;
        public final int matchesScouted;
        public final double avgAutoScored;
        public final double avgTeleopScored;
        public final double climbRate;

        public RobotStats(int robotTeamNumber, int matchesScouted,
                          double avgAutoScored, double avgTeleopScored, double climbRate) {
            this.robotTeamNumber = robotTeamNumber;
            this.matchesScouted = matchesScouted;
            this.avgAutoScored = avgAutoScored;
            this.avgTeleopScored = avgTeleopScored;
            this.climbRate = climbRate;
        }
    }

    public RobotStats computeStats(int robotTeamNumber, List<ScoutingEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return new RobotStats(robotTeamNumber, 0, 0.0, 0.0, 0.0);
        }

        double totalAuto = 0.0;
        double totalTeleop = 0.0;
        int climbs = 0;

        for (ScoutingEntry entry : entries) {
            if (entry.getAutoData() != null) {
                totalAuto += entry.getAutoData().getGamePiecesScored();
            }
            if (entry.getTeleopData() != null) {
                totalTeleop += entry.getTeleopData().getGamePiecesScored();
            }
            if (entry.getEndgameData() != null) {
                String status = entry.getEndgameData().getClimbStatus();
                if (status != null && !status.isEmpty() && !"none".equalsIgnoreCase(status)) {
                    climbs++;
                }
            }
        }

        int count = entries.size();
        return new RobotStats(
                robotTeamNumber,
                count,
                totalAuto / count,
                totalTeleop / count,
                (double) climbs / count
        );
    }
}
