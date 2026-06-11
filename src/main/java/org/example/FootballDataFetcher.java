package org.example;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Fetches football match data from the football-data.org API
 * Free at: https://www.football-data.org/
 */
public class FootballDataFetcher {
    private static final Logger logger = Logger.getLogger(FootballDataFetcher.class.getName());
    private static final String API_BASE_URL = "https://api.football-data.org/v4";
    private static final String API_KEY = Config.FOOTBALL_API_KEY;

    /**
     * Loads all matches for the current matchday of the 2026 World Cup
     * @return List of all upcoming matches
     */
    public static List<Match> fetchUpcomingMatches() {
        List<Match> matches = new ArrayList<>();
        try {
            // World Cup 2026 Competition ID
            String url = API_BASE_URL + "/competitions/WC/matches?status=SCHEDULED";
            String response = makeApiRequest(url);

            JSONObject json = new JSONObject(response);
            JSONArray matchesArray = json.getJSONArray("matches");

            for (int i = 0; i < matchesArray.length(); i++) {
                JSONObject matchJson = matchesArray.getJSONObject(i);

                int id = matchJson.getInt("id");
                JSONObject homeTeam = matchJson.getJSONObject("homeTeam");
                JSONObject awayTeam = matchJson.getJSONObject("awayTeam");
                String date = matchJson.getString("utcDate");
                String status = matchJson.getString("status");

                String homeTeamName = "Unknown";
                String awayTeamName = "Unknown";
                
                if (homeTeam != null && homeTeam.has("name") && !homeTeam.isNull("name")) {
                    homeTeamName = homeTeam.getString("name");
                }
                if (awayTeam != null && awayTeam.has("name") && !awayTeam.isNull("name")) {
                    awayTeamName = awayTeam.getString("name");
                }

                Match match = new Match(
                        id,
                        homeTeamName,
                        awayTeamName,
                        date,
                        status
                );

                enrichMatchWithTeamStats(match);

                matches.add(match);
            }

            logger.info("Successfully loaded " + matches.size() + " upcoming matches");
            return matches;

        } catch (Exception e) {
            logger.severe("Error loading matches: " + e.getMessage());
            e.printStackTrace();
            return matches;
        }
    }

    /**
     * Enriches match data with team statistics for better predictions
     */
    private static void enrichMatchWithTeamStats(Match match) {
        try {
            // Simplified form score calculation
            // In practice, one would analyze the last 5 matches here
            match.homeFormScore = 50 + Math.random() * 30; // 50-80
            match.awayFormScore = 50 + Math.random() * 30;

            logger.info("Stats loaded for: " + match.homeTeam + " vs " + match.awayTeam);
        } catch (Exception e) {
            logger.warning("Error loading stats: " + e.getMessage());
        }
    }

    /**
     * Makes an HTTP request to the API
     */
    private static String makeApiRequest(String url) throws Exception {
        HttpClient httpClient = HttpClients.createDefault();
        HttpGet request = new HttpGet(url);
        request.setHeader("X-Auth-Token", API_KEY);

        StringBuilder response = new StringBuilder();

        try (ClassicHttpResponse httpResponse = (ClassicHttpResponse) httpClient.executeOpen(null, request, null)) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(httpResponse.getEntity().getContent()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }
        }

        return response.toString();
    }

    /**
     * Returns a mock dataset for local tests (when API is unavailable)
     */
    public static List<Match> getMockMatches() {
        List<Match> matches = new ArrayList<>();

        Match m1 = new Match(1, "Germany", "Australia", "2026-06-09T20:00:00Z", "SCHEDULED");
        m1.homeFormScore = 75;
        m1.awayFormScore = 55;
        matches.add(m1);

        Match m2 = new Match(2, "Spain", "Costa Rica", "2026-06-10T20:00:00Z", "SCHEDULED");
        m2.homeFormScore = 80;
        m2.awayFormScore = 45;
        matches.add(m2);

        return matches;
    }
}

