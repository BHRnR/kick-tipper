package org.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

/**
 * Browser bot for automatic submission of predictions on kicktipp.com
 */
public class KicktippBot {
    private static final Logger logger = Logger.getLogger(KicktippBot.class.getName());
    private WebDriver driver;
    private WebDriverWait wait;

    /**
     * Initializes the browser and logs into Kicktipp
     */
    public boolean initialize() {
        try {
            logger.info("Attempting to initialize WebDriver with Chrome...");
            
            // Setup WebDriver - WebDriverManager will handle Chrome binary download
            try {
                WebDriverManager.chromedriver().setup();
            } catch (Exception e) {
                logger.warning("WebDriverManager setup failed, attempting manual setup: " + e.getMessage());
                logger.info("Please install Chrome or Chromium browser from https://www.google.com/chrome/");
                return false;
            }
            
            ChromeOptions options = new ChromeOptions();

            if (Config.HEADLESS_MODE) {
                options.addArguments("--headless");
            }
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-notifications");

            // Attempt to create driver
            try {
                driver = new ChromeDriver(options);
                wait = new WebDriverWait(driver, Duration.ofSeconds(Config.TIMEOUT_SECONDS));
                logger.info("Chrome Driver initialized successfully");
            } catch (Exception e) {
                logger.severe("Failed to create ChromeDriver: " + e.getMessage());
                logger.info("Chrome browser appears to be missing. Please:");
                logger.info("  Option 1: Install Google Chrome from https://www.google.com/chrome/");
                logger.info("  Option 2: Install Chromium from https://www.chromium.org/");
                logger.info("  Option 3: Check that Chrome is installed at: C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
                return false;
            }

            // Login to Kicktipp
            if (!loginToKicktipp()) {
                return false;
            }

            return true;

        } catch (Exception e) {
            logger.severe("Error initializing bot: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Logs into Kicktipp with multiple selector strategies
     */
    private boolean loginToKicktipp() {
        try {
            logger.info("Attempting login to kicktipp.com...");
            logger.info("If you see issues, make sure you are logged OUT of kicktipp.com in your regular browser first.");

            driver.get(Config.KICKTIPP_URL);

            // Add a longer wait time for page load
            Thread.sleep(2000);

            // Try multiple selector strategies
            boolean formFound = false;

            // Strategy 1: Try name="email" input
            if (tryLoginWithEmailInput()) {
                formFound = true;
            }

            // If first strategy fails, take screenshot and show better error
            if (!formFound) {
                logger.info("Email input field not found with standard selectors.");
                saveScreenshot("kicktipp_login_page.png");
                logger.info("Screenshot saved to: kicktipp_login_page.png");
                logger.info("DEBUGGING HINT: The website structure may have changed.");
                logger.info("Please check:");
                logger.info("  1. That you are accessing the correct URL: " + Config.KICKTIPP_URL);
                logger.info("  2. That kicktipp.com is not showing CAPTCHA or other blocks");
                logger.info("  3. Try visiting kicktipp.com manually to verify it works");
                return false;
            }

            logger.info("Successfully logged in to Kicktipp");
            return true;

        } catch (Exception e) {
            logger.severe("Login failed: " + e.getMessage());
            try {
                saveScreenshot("kicktipp_login_error.png");
                logger.info("Error screenshot saved to: kicktipp_login_error.png");
            } catch (IOException ioEx) {
                logger.warning("Could not save screenshot: " + ioEx.getMessage());
            }
            return false;
        }
    }

    /**
     * Attempts login using multiple selector strategies
     */
    private boolean tryLoginWithEmailInput() throws InterruptedException {
        try {
            logger.info("\n=== Attempting email field discovery ===");
            
            Thread.sleep(2000); // Wait for page to fully load
            
            // Strategy 1: By name attribute
            if (findAndFillField("email", "password", "Try 1: By name attribute")) {
                return true;
            }
            
            // Strategy 2: By id attribute
            if (findAndFillFieldById("*email*", "*password*", "Try 2: By ID containing 'email'/'password'")) {
                return true;
            }
            
            // Strategy 3: By type attribute (more generic)
            if (findAndFillByType("Try 3: By input type")) {
                return true;
            }
            
            // Strategy 4: Debug - show what inputs are actually on page
            logger.info("\n=== Page Analysis (Debug) ===");
            showPageInputs();
            
            return false;

        } catch (Exception e) {
            logger.info("Strategy failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Find field by name and fill both email and password
     */
    private boolean findAndFillField(String emailAttr, String passwordAttr, String strategyName) {
        try {
            logger.info(strategyName + "...");
            
            wait.until(ExpectedConditions.presenceOfElementLocated(By.name(emailAttr)));
            
            var emailInput = driver.findElement(By.name(emailAttr));
            emailInput.clear();
            emailInput.sendKeys(Config.KICKTIPP_EMAIL);
            logger.info("  Email entered with name='" + emailAttr + "'");

            var passwordInput = driver.findElement(By.name(passwordAttr));
            passwordInput.clear();
            passwordInput.sendKeys(Config.KICKTIPP_PASSWORD);
            logger.info("  Password entered with name='" + passwordAttr + "'");

            // Try to click login button
            if (clickLoginButton()) {
                return true;
            }
            
            return false;

        } catch (Exception e) {
            logger.info("  Failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Find field by id attribute containing pattern
     */
    private boolean findAndFillFieldById(String emailPattern, String passwordPattern, String strategyName) {
        try {
            logger.info(strategyName + "...");
            
            // Find email input by xpath with contains
            var emailInputs = driver.findElements(By.xpath("//input[contains(@id, 'email') or contains(@id, 'mail') or contains(@id, 'user')]"));
            
            if (emailInputs.isEmpty()) {
                logger.info("  No email input found");
                return false;
            }
            
            var emailInput = emailInputs.get(0);
            emailInput.clear();
            emailInput.sendKeys(Config.KICKTIPP_EMAIL);
            logger.info("  Email entered with id: " + emailInput.getAttribute("id"));

            var passwordInputs = driver.findElements(By.xpath("//input[contains(@type, 'password')]"));
            if (passwordInputs.isEmpty()) {
                logger.info("  No password input found");
                return false;
            }
            
            var passwordInput = passwordInputs.get(0);
            passwordInput.clear();
            passwordInput.sendKeys(Config.KICKTIPP_PASSWORD);
            logger.info("  Password entered with id: " + passwordInput.getAttribute("id"));

            if (clickLoginButton()) {
                return true;
            }
            
            return false;

        } catch (Exception e) {
            logger.info("  Failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Find fields by type attribute
     */
    private boolean findAndFillByType(String strategyName) {
        try {
            logger.info(strategyName + "...");
            
            var emailInputs = driver.findElements(By.xpath("//input[@type='email' or @type='text']"));
            var passwordInputs = driver.findElements(By.xpath("//input[@type='password']"));
            
            if (emailInputs.isEmpty() || passwordInputs.isEmpty()) {
                logger.info("  Email or password input not found");
                return false;
            }
            
            // Use first email-like field
            var emailInput = emailInputs.get(0);
            emailInput.clear();
            emailInput.sendKeys(Config.KICKTIPP_EMAIL);
            logger.info("  Email entered");

            var passwordInput = passwordInputs.get(0);
            passwordInput.clear();
            passwordInput.sendKeys(Config.KICKTIPP_PASSWORD);
            logger.info("  Password entered");

            if (clickLoginButton()) {
                return true;
            }
            
            return false;

        } catch (Exception e) {
            logger.info("  Failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Try multiple ways to click the login button
     */
    private boolean clickLoginButton() {
        try {
            // Strategy 1: Find button by text "Login"
            var buttons = driver.findElements(By.xpath("//button[contains(text(), 'Login') or contains(text(), 'Anmelden')]"));
            if (!buttons.isEmpty()) {
                buttons.get(0).click();
                logger.info("  Login button clicked (by text)");
                Thread.sleep(3000);
                return true;
            }
            
            // Strategy 2: Find submit button
            var submitButtons = driver.findElements(By.xpath("//button[@type='submit']"));
            if (!submitButtons.isEmpty()) {
                submitButtons.get(0).click();
                logger.info("  Login button clicked (submit type)");
                Thread.sleep(3000);
                return true;
            }
            
            // Strategy 3: Try Enter key
            logger.info("  Using Enter key to submit");
            driver.findElement(By.xpath("//input[@type='password']")).sendKeys(Keys.RETURN);
            Thread.sleep(3000);
            return true;

        } catch (Exception e) {
            logger.info("  Could not click login button: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Show all input fields on page for debugging
     */
    private void showPageInputs() {
        try {
            // Try to show page info via JavaScript
            logger.info("=== JavaScript Page Analysis ===");
            
            // Check if page loaded
            Object pageReady = driver.executeScript("return document.readyState;");
            logger.info("Document ready state: " + pageReady);
            
            // Get all inputs via JavaScript
            long inputCount = (Long) driver.executeScript("return document.querySelectorAll('input').length;");
            logger.info("Total input elements on page (JS): " + inputCount);
            
            // Get current URL
            logger.info("Current page URL: " + driver.getCurrentUrl());
            
            // Get page title
            logger.info("Page title: " + driver.getTitle());
            
            // Try native Selenium method
            var allInputs = driver.findElements(By.tagName("input"));
            logger.info("Selenium found " + allInputs.size() + " input fields:");
            
            for (int i = 0; i < allInputs.size() && i < 10; i++) {
                var input = allInputs.get(i);
                String id = input.getAttribute("id");
                String name = input.getAttribute("name");
                String type = input.getAttribute("type");
                String className = input.getAttribute("class");
                String placeholder = input.getAttribute("placeholder");
                boolean visible = input.isDisplayed();
                
                logger.info(String.format("  [%d] type=%s, name=%s, id=%s, visible=%s, placeholder=%s",
                        i, type, name, id, visible, placeholder));
            }
            
            var allButtons = driver.findElements(By.tagName("button"));
            logger.info("Selenium found " + allButtons.size() + " buttons:");
            
            for (int i = 0; i < allButtons.size() && i < 5; i++) {
                var btn = allButtons.get(i);
                String text = btn.getText();
                String id = btn.getAttribute("id");
                String className = btn.getAttribute("class");
                String type = btn.getAttribute("type");
                boolean visible = btn.isDisplayed();
                
                logger.info(String.format("  [%d] type=%s, text='%s', id=%s, visible=%s",
                        i, type, text, id, visible));
            }
            
            // Check for divs that might be styled as inputs
            logger.info("\nChecking for styled input elements...");
            long divInputs = (Long) driver.executeScript(
                "return document.querySelectorAll('div[role=\"textbox\"], div[role=\"button\"]').length;");
            logger.info("Found " + divInputs + " styled form elements");
            
        } catch (Exception e) {
            logger.warning("Could not show page inputs: " + e.getMessage());
        }
    }

    /**
     * Saves a screenshot for debugging
     */
    private void saveScreenshot(String filename) throws IOException {
        if (!(driver instanceof TakesScreenshot)) {
            logger.warning("Driver does not support screenshots");
            return;
        }

        File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        try (FileOutputStream os = new FileOutputStream(filename)) {
            os.write(java.nio.file.Files.readAllBytes(screenshot.toPath()));
            logger.info("Screenshot saved: " + filename);
        }
    }

    /**
     * Submits a prediction to Kicktipp
     */
    public boolean submitPrediction(Prediction prediction) {
        try {
            logger.info("Submitting prediction: " + prediction.match.homeTeam + " vs " +
                       prediction.match.awayTeam + " = " + prediction.prediction);

            // Find the match element for this match
            // These selectors need to be adjusted based on kicktipp.com structure
            String matchXpath = String.format(
                    "//div[contains(., '%s') and contains(., '%s')]",
                    prediction.match.homeTeam, prediction.match.awayTeam
            );

            var matchElement = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath(matchXpath))
            );

            // Find input field for this match
            // Enter "1", "X" or "2"
            var tipInput = matchElement.findElement(By.xpath(".//input[@type='text']"));
            tipInput.clear();
            tipInput.sendKeys(prediction.prediction);
            tipInput.sendKeys(Keys.RETURN);

            Thread.sleep(1000); // Brief delay for saving
            logger.info("Prediction submitted");
            return true;

        } catch (Exception e) {
            logger.warning("Error submitting prediction: " + e.getMessage());
            return false;
        }
    }

    /**
     * Submits all predictions to Kicktipp (or shows as demo)
     */
    public void submitAllPredictions(List<Prediction> predictions) {
        if (Config.DEMO_MODE || driver == null) {
            logger.info("\n--- DEMO MODE: Predictions to be submitted ---\n");

            for (int i = 0; i < predictions.size(); i++) {
                Prediction p = predictions.get(i);
                logger.info(String.format("[%d/%d] %s vs %s -> %s (%.0f%% confidence)",
                        i + 1, predictions.size(),
                        p.match.homeTeam,
                        p.match.awayTeam,
                        p.prediction,
                        p.confidence * 100));
            }

            logger.info("\nTotal: " + predictions.size() + " predictions");
            logger.info("\nTo actually submit these tips to Kicktipp:");
            logger.info("  1. Fix the HTML selectors in KicktippBot.java");
            logger.info("  2. Set Config.DEMO_MODE = false");
            logger.info("  3. Run the bot again\n");
            return;
        }

        int successful = 0;
        int failed = 0;

        logger.info("Starting submission of " + predictions.size() + " predictions...");

        for (Prediction prediction : predictions) {
            for (int attempt = 0; attempt < Config.RETRY_ATTEMPTS; attempt++) {
                if (submitPrediction(prediction)) {
                    successful++;
                    break;
                } else if (attempt < Config.RETRY_ATTEMPTS - 1) {
                    logger.info("Retry " + (attempt + 1) + "/" + (Config.RETRY_ATTEMPTS - 1));
                    try {
                        Thread.sleep(Config.RETRY_DELAY_MS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    failed++;
                }
            }
        }

        logger.info(String.format("Completed! %d successful, %d failed submissions",
                successful, failed));
    }

    /**
     * Closes the browser
     */
    public void close() {
        if (driver != null) {
            driver.quit();
            logger.info("Browser closed");
        }
    }
}

