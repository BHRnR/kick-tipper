# Quick Start - 5 Minute Setup

## Step 1: Get API Key (2 Min)

### Go to football-data.org
1. https://www.football-data.org/ -> click "Sign Up"
2. Register (free)
3. Confirm your email
4. Copy your API key
5. **Open** `src/main/java/org/example/Config.java`
6. Replace on line 9: `"YOUR_API_KEY_HERE"` -> your actual API key

```java
// BEFORE:
public static final String FOOTBALL_API_KEY = "YOUR_API_KEY_HERE";

// AFTER:
public static final String FOOTBALL_API_KEY = "abc123def456xyz789";
```

## Step 2: Enter Kicktipp Credentials (1 Min)

**Open** `src/main/java/org/example/Config.java` and fill in:

```java
public static final String KICKTIPP_EMAIL = "your-email@example.com";  // YOUR EMAIL
public static final String KICKTIPP_PASSWORD = "your-password";         // YOUR PASSWORD
public static final String KICKTIPP_COMMUNITY_ID = "";                  // OPTIONAL
```

## Step 3: Start Project (2 Min)

### Option A: Windows Batch (easy)
```powershell
Double-click: run.bat
```

### Option B: Windows PowerShell
```powershell
PowerShell -ExecutionPolicy Bypass -File run.ps1
```

### Option C: Command Line
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

### Option D: IntelliJ IDE
1. Right-click on `Main.java`
2. Click "Run"

---

## What Happens Now?

```
1. Bot loads Chrome
2. Logs in to kicktipp.com
3. Fetches World Cup matches from API
4. Calculates probable outcomes
5. Automatically submits predictions
6. Done!
```

---

## Common Errors

| Error | Solution |
|-------|----------|
| "Chrome not found" | Install Chrome/Edge |
| "Login failed" | Check email/password, disable 2FA |
| "Maven not found" | Install Maven: https://maven.apache.org |
| "Java not found" | Install Java JDK 17+ |

---

## More Info

- **Full Documentation**: `README.md`
- **Configuration**: `CONFIG_TEMPLATE.txt`
- **Source Code**: `src/main/java/org/example/`

---

Have fun!


