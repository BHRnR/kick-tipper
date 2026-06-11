package org.example;

/**
 * Central configuration for the Kicktipp bot
 */
public class Config {
    // === Football API Configuration ===
    // Free at: https://www.api-football.com/
    public static final String FOOTBALL_API_KEY = "";
    public static final String FOOTBALL_API_BASE_URL = "https://api-football-v1.p.rapidapi.com";
    public static final String RAPIDAPI_HOST = "api-football-v1.p.rapidapi.com";

    // === Kicktipp Configuration ===
    public static final String KICKTIPP_EMAIL = "";
    public static final String KICKTIPP_PASSWORD = "";
    public static final String KICKTIPP_URL = "https://www.kicktipp.com";
    public static final String KICKTIPP_COMMUNITY_ID = ""; // Community ID from URL

    // === Bot Configuration ===
    public static final int TIMEOUT_SECONDS = 20;
    public static final boolean HEADLESS_MODE = false; // Show browser window - IMPORTANT: kicktipp blocks headless!
    public static final boolean DEMO_MODE = false;
    public static final int RETRY_ATTEMPTS = 3;
    public static final int RETRY_DELAY_MS = 2000;

    // === Prediction Configuration ===
    public static final double HOME_ADVANTAGE_FACTOR = 1.2; // 20% home advantage
    public static final double FORM_WEIGHT = 0.3; // Weight of current form
    public static final double HEAD_TO_HEAD_WEIGHT = 0.2; // Weight of H2H statistics
}

