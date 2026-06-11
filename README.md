# Kicktipp Prediction Bot

An automated bot for the World Cup that:
1. Fetches match data from a football API
2. Calculates probable outcomes
3. Automatically submits predictions to kicktipp.com

## Architecture

```
┌──────────────────────────────────────────────────┐
│  Main.java - Orchestrates the entire workflow    │
└───────┬──────────────────────┬──────────────┬────┘
        │                      │              │
   ┌────▼─────────┐   ┌────────▼──────┐   ┌──▼────────────┐
   │ FootballData │   │ Prediction    │   │ KicktippBot   │
   │ Fetcher      │   │ Engine        │   │               │
   │              │   │               │   │ (Selenium)    │
   │ • API calls  │   │ • Statistics  │   │ • Login       │
   │ • Team stats │   │ • Predictions │   │ • Input tips  │
   └──────────────┘   └───────────────┘   └───────────────┘
        │                     │                     │
   Data sources         Algorithms      Browser automation
```

## Components

| Class | Task |
|-------|------|
| `Config.java` | Central configuration (API keys, credentials) |
| `Match.java` | Data model for a football match |
| `Prediction.java` | Data model for a prediction |
| `FootballDataFetcher.java` | Loads matches and statistics from API |
| `PredictionEngine.java` | Calculates probable outcomes |
| `KicktippBot.java` | Automates predictions via Selenium |
| `Main.java` | Orchestrates workflow (1->2->3) |

## Setup

### 1. Get API Keys

**Option A: football-data.org (recommended)**
- Free API at https://www.football-data.org/
- Free: 10 requests/minute
- Enter API key in `Config.java`

**Option B: api-football.com**
- Free at https://www.api-football.com/
- Simple stats, but limited

### 2. Enter Kicktipp Credentials

In `Config.java`:
```java
public static final String KICKTIPP_EMAIL = "your-email@example.com";
public static final String KICKTIPP_PASSWORD = "your-password";
public static final String KICKTIPP_COMMUNITY_ID = "123456"; // From URL
```

### 3. Install Dependencies

```bash
mvn clean install
```

### 4. Start Bot

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

Or in IDE: `Main.java` -> Right-click -> `Run`

## How it Works

### Part 1: Fetch Data
```
FootballDataFetcher.fetchUpcomingMatches()
├─ Fetch all World Cup matches from API
├─ Extract team names, dates, status
└─ Enrich with statistics (form, history)
```

### Part 2: Make Predictions
```
PredictionEngine.predictMatch(match)
├─ Calculate strength score for both teams
│  ├─ Base: Current form (0-100)
│  ├─ Factor: Home advantage (1.2x)
│  └─ Weight: H2H data, last 5 matches
├─ Normalize to probabilities
└─ Tip: "1" (home win), "X" (draw), "2" (away win)
```

### Part 3: Submit Predictions
```
KicktippBot.submitAllPredictions()
├─ Login to kicktipp.com (Selenium Chrome)
├─ Iterate through each prediction
│  ├─ Find match on page
│  ├─ Write prediction in input field
│  └─ Retry on error (3x)
└─ Logout
```

## Configuration

In `Config.java`:

```java
// Timeout for Selenium
public static final int TIMEOUT_SECONDS = 10;

// Browser mode (false = visible, true = headless)
public static final boolean HEADLESS_MODE = false;

// Prediction parameters
public static final double HOME_ADVANTAGE_FACTOR = 1.2;
public static final double FORM_WEIGHT = 0.3;
```

## Mock Data for Tests

If API unavailable -> automatically use mock data:
```java
FootballDataFetcher.getMockMatches()
// Returns 2 test matches
```

## Error Handling

- API errors -> Mock data as fallback
- Login failed -> Warning + abort
- Prediction submission failed -> Automatic retry (3x)
- Browser errors -> Graceful shutdown

## Logs

Everything is logged to the console:
```
=== KICKTIPP PREDICTION BOT - V1.0 ===
[STEP 1] Loading match data...
Successfully loaded 8 upcoming matches
[STEP 2] Calculating predictions...
[STEP 3] Submitting predictions to Kicktipp...
Successfully logged in to Kicktipp
Submitting prediction: Germany vs Australia = 1
Bot completed successfully!
```

## Future Improvements

**Phase 2 (once basic version works):**
- Smarter predictions: ML model training
- Scheduler: Run bot daily at 8 AM
- Database: Store results for analysis
- Web UI: Dashboard instead of console
- Multiple communities: Deploy bot to multiple prediction games

**Phase 3:**
- Multiple API sources combined
- Strategy patterns: Conservative vs. Aggressive
- Odds analysis: Optimal predictions based on betting odds
- Real-time updates: Injuries, weather considerations

## Troubleshooting

| Problem | Solution |
|---------|----------|
| "API key invalid" | Check API key in Config.java |
| "Login failed" | Check email/password, disable 2FA |
| "Browser not started" | Check ChromeDriver version (`mvn dependency:tree`) |
| "Predictions not submitted" | Kicktipp structure changed -> adjust selectors in `KicktippBot.java` |

## Legal Notes

- Bot respects kicktipp.com Terms of Service
- For personal use only
- Use access only with your own account

---

Have fun at the World Cup!


