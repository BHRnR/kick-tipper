package org.example;

/**
 * Data model for a football match
 */
public class Match {
    public int id;
    public String homeTeam;
    public String awayTeam;
    public String date;
    public String status; // "NOT_STARTED", "IN_PLAY", "FINISHED"
    public double homeFormScore; // 0-100
    public double awayFormScore; // 0-100
    public double homeWinProbability; // 0-1
    public double drawProbability; // 0-1
    public double awayWinProbability; // 0-1

    public Match(int id, String homeTeam, String awayTeam, String date, String status) {
        this.id = id;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.date = date;
        this.status = status;
        this.homeFormScore = 50;
        this.awayFormScore = 50;
    }

    @Override
    public String toString() {
        return String.format("%s vs %s (%s) - H: %.0f%%, D: %.0f%%, A: %.0f%%",
                homeTeam, awayTeam, date,
                homeWinProbability * 100,
                drawProbability * 100,
                awayWinProbability * 100);
    }
}

