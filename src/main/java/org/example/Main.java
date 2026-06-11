package org.example;

import java.util.List;
import java.util.logging.Logger;

/**
 * Main entry point for the Kicktipp prediction bot
 * <p>
 * Workflow:
 * 1. Load matches from the football API
 * 2. Calculate predictions based on statistics
 * 3. Automatically submit predictions to kicktipp.com (via Selenium)
 */
public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        logger.info("===================================================");
        logger.info("  KICKTIPP PREDICTION BOT - V1.0");
        logger.info("===================================================");

        KicktippBot bot = new KicktippBot();

        try {
            // STEP 1: Load match data
            logger.info("\n[STEP 1] Loading match data...");
            List<Match> matches = FootballDataFetcher.fetchUpcomingMatches();

            // Fallback: Use mock data if API is unavailable
            if (matches.isEmpty()) {
                logger.warning("No matches loaded from API, using mock data");
                matches = FootballDataFetcher.getMockMatches();
            }

            if (matches.isEmpty()) {
                logger.severe("No matches available!");
                return;
            }

            // STEP 2: Calculate predictions
            logger.info("\n[STEP 2] Calculating predictions...");
            List<Prediction> predictions = PredictionEngine.predictMatches(matches);

            // STEP 3: Submit predictions to Kicktipp
            logger.info("\n[STEP 3] Submitting predictions to Kicktipp...");

            // Start bot with login
            if (!bot.initialize()) {
                logger.severe("Kicktipp bot could not be initialized!");
                logger.info("HINT: Check the debugging output above for selector information");
                logger.info("The bot printed all input fields and buttons found on the page.");
                logger.info("Use that information to fix the selectors in KicktippBot.java");
                return;
            }

            // Send all predictions
            bot.submitAllPredictions(predictions);

            logger.info("\n===================================================");
            logger.info("  Bot completed successfully!");
            logger.info("===================================================\n");

        } catch (Exception e) {
            logger.severe("Critical error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Cleanup
            bot.close();
        }
    }
}
