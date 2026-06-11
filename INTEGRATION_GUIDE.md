# Kicktipp Integration Guide

## Problem: Website Selectors Changed

The bot takes a screenshot when login fails. Use that to identify the new HTML selectors.

---

## Step-by-Step: Fix the Selectors

### 1. Run the bot once to get a screenshot
```bash
java -jar target/kick-tipper.jar
```

This will create: `kicktipp_login_page.png`

### 2. Open the screenshot and inspect the login form elements

You need to find:
- Email input field selector
- Password input field selector  
- Login button selector

### 3. Update `KicktippBot.java`

In the `tryLoginWithEmailInput()` method (around line 110-140), update the selectors.

**Current code:**
```java
wait.until(ExpectedConditions.presenceOfElementLocated(By.name("email")));
var emailInput = driver.findElement(By.name("email"));
var passwordInput = driver.findElement(By.name("password"));
```

**Replace with actual selectors, for example:**

```java
// If email field uses id "mail_input"
wait.until(ExpectedConditions.presenceOfElementLocated(By.id("mail_input")));
var emailInput = driver.findElement(By.id("mail_input"));

// If password field uses class "pwd-field"
var passwordInput = driver.findElement(By.className("pwd-field"));
```

### 4. Find Selectors Using Browser DevTools

Manual approach:
1. Open kicktipp.com in Chrome
2. Right-click on email input box
3. Select "Inspect" 
4. Look for: `name`, `id`, `class`, or `xpath` attributes
5. Use the most reliable selector

### 5. Update Login Button Selector

**Current:**
```java
var loginButton = driver.findElements(By.xpath("//button[contains(text(), 'Login')]"))
```

**Alternative selectors to try:**
```java
// Option A: By ID
By.id("login-btn")

// Option B: By class
By.className("login-button")

// Option C: By xpath with different text
By.xpath("//button[@type='submit']")
```

### 6. Re-build and Test

```bash
# 1. Update Config.java to disable demo mode
public static final boolean DEMO_MODE = false;

# 2. Rebuild
mvn clean package -DskipTests=true

# 3. Run with actual login
java -jar target/kick-tipper.jar
```

---

## Common Selectors on Modern Websites

HTML structure often looks like:
```html
<input type="email" id="user-email" name="email" class="form-control" />
<input type="password" id="user-password" name="password" class="form-control" />
<button type="submit" id="login-btn" class="btn btn-primary">Login</button>
```

Try selectors in this order of reliability:
1. `id` (most specific, usually most reliable)
2. `name` (works if unique)
3. CSS class (less reliable, may shared by multiple elements)
4. `xpath` (powerful but fragile with DOM changes)

---

## Debugging Tips

### Enable Browser Window
Set in `Config.java`:
```java
public static final boolean HEADLESS_MODE = false;  // See browser while running
```

### Add more logging
In `KicktippBot.java`:
```java
logger.info("Trying to find email input...");
logger.info("Page title: " + driver.getTitle());
logger.info("Page source length: " + driver.getPageSource().length());
```

### Take additional screenshots
```java
saveScreenshot("after_email_entered.png");
```

---

## If All Else Fails

### Option 1: Use Playwright (alternative to Selenium)
Modern alternative with better debugging:
```xml
<dependency>
    <groupId>com.microsoft.playwright</groupId>
    <artifactId>playwright</artifactId>
    <version>1.40.0</version>
</dependency>
```

### Option 2: API-based solution
Some sites have hidden APIs. Check Network tab in Chrome DevTools → XHR requests when logging in.

### Option 3: Headless browser with debugging
```java
options.addArguments("--disable-blink-features=AutomationControlled");
driver.executeScript("Object.defineProperty(navigator, 'webdriver', {get: () => false})");
```

---

## Testing Your Selectors in Console

Before integrating into Java, test selectors in browser console:

```javascript
// Test email selector
document.querySelector('[name="email"]')
document.getElementById('user-email')
document.querySelectorAll('.form-control')[0]

// Test password selector  
document.querySelector('[name="password"]')
document.getElementById('user-password')

// Test login button
document.querySelector('button:contains("Login")')
document.querySelector('button[type="submit"]')
document.getElementById('login-btn')
```

---

## Need Help?

1. Check `kicktipp_login_page.png` for current page structure
2. Open your regular browser and visit kicktipp.com
3. Compare the HTML structure between both
4. Update selectors accordingly
5. Run bot again

Good luck!

