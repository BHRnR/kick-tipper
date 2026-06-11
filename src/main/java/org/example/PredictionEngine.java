package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Engine for match predictions based on team statistics
 */
public class PredictionEngine {
    private static final Logger logger = Logger.getLogger(PredictionEngine.class.getName());

    /**
     * Creates predictions for a list of matches
     */
    public static List<Prediction> predictMatches(List<Match> matches) {
        List<Prediction> predictions = new ArrayList<>();

        for (Match match : matches) {
            Prediction prediction = predictMatch(match);
            predictions.add(prediction);
            logger.info(prediction.toString());
        }

        return predictions;
    }

    /**
     * Makes a prediction for a single match
     */
    public static Prediction predictMatch(Match match) {
        // Calculate score for home team and away team
        double homeScore = calculateTeamScore(match.homeFormScore, true);
        double awayScore = calculateTeamScore(match.awayFormScore, false);

        // Normalize to probabilities
        normalizeProbabilities(match, homeScore, awayScore);

        // Determine the best prediction
        String prediction;
        double confidence;
        String reasoning;

        if (match.homeWinProbability >= match.drawProbability &&
            match.homeWinProbability >= match.awayWinProbability) {
            prediction = "1"; // Home win
            confidence = match.homeWinProbability;
            reasoning = String.format("Home team %s stronger (Form: %.0f)",
                    match.homeTeam, match.homeFormScore);
        } else if (match.awayWinProbability >= match.drawProbability) {
            prediction = "2"; // Away win
            confidence = match.awayWinProbability;
            reasoning = String.format("Away team %s stronger (Form: %.0f)",
                    match.awayTeam, match.awayFormScore);
        } else {
            prediction = "X"; // Draw
            confidence = match.drawProbability;
            reasoning = "Teams are balanced";
        }

        return new Prediction(match, prediction, confidence, reasoning);
    }

    /**
     * Calculates a strength score for a team
     * @param formScore Form score (0-100)
     * @param isHome true if home team
     */
    private static double calculateTeamScore(double formScore, boolean isHome) {
        double score = formScore;

        // Add home advantage
        if (isHome) {
            score *= Config.HOME_ADVANTAGE_FACTOR;
        }

        return Math.max(0, Math.min(100, score)); // Clamp to 0-100
    }

    /**
     * Normalizes scores to probabilities (0-1)
     */
    private static void normalizeProbabilities(Match match, double homeScore, double awayScore) {
        double total = homeScore + awayScore;

        // 60% Home vs Away Win, 40% Draw
        match.homeWinProbability = (homeScore / total) * 0.6;
        match.awayWinProbability = (awayScore / total) * 0.6;
        match.drawProbability = 0.4;

        // Adjustment: Reduce draw probability if one team is much stronger
        double diff = Math.abs(homeScore - awayScore);
        if (diff > 20) {
            match.drawProbability = 0.2;
            double adjustment = 0.2 / 0.6;
            match.homeWinProbability *= adjustment;
            match.awayWinProbability *= adjustment;
        }

        // Ensure all probabilities sum to 1.0
        double total2 = match.homeWinProbability + match.drawProbability + match.awayWinProbability;
        match.homeWinProbability /= total2;
        match.drawProbability /= total2;
        match.awayWinProbability /= total2;
    }
}

