package org.example;

/**
 * Data model for a match prediction with tip
 */
public class Prediction {
    public Match match;
    public String prediction; // "1" (home win), "X" (draw), "2" (away win)
    public double confidence; // 0-1
    public String reasoning; // Reasoning for the prediction

    public Prediction(Match match, String prediction, double confidence, String reasoning) {
        this.match = match;
        this.prediction = prediction;
        this.confidence = confidence;
        this.reasoning = reasoning;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s vs %s: Prediction %s (%.0f%% confidence) - %s",
                match.date, match.homeTeam, match.awayTeam, prediction,
                confidence * 100, reasoning);
    }
}

