package com.aetest.ai;

import com.aetest.utils.ConfigReader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * SmartElement — AI-powered self-healing locator wrapper.
 *
 * Usage:  SmartElement.locate(driver, "login_button").click();
 *
 * When a locator fails (NoSuchElementException), it:
 *   1. Grabs the current page DOM
 *   2. Asks Claude to find the correct locator
 *   3. Retries with the healed locator
 *   4. Logs the healed locator to healed/healed_locators.json for review
 */
public class SmartElement {

    private static final ObjectMapper mapper  = new ObjectMapper();
    private static final int          DOM_TRIM = 4000; // chars sent to Claude

    // ─────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────

    public static WebElement locate(WebDriver driver, String locatorKey) {
        try {
            Map<String, String> loc = loadLocator(locatorKey);
            return driver.findElement(buildBy(loc.get("by"), loc.get("value")));

        } catch (NoSuchElementException e) {
            System.out.println("\n[SmartElement] ⚠ Locator failed: " + locatorKey);
            System.out.println("[SmartElement] Attempting AI self-healing...");
            return heal(driver, locatorKey, e);
        }
    }

    // ─────────────────────────────────────────────
    //  Healing logic
    // ─────────────────────────────────────────────

    private static WebElement heal(WebDriver driver, String locatorKey, Exception originalError) {
        try {
            // Capture page DOM (trimmed to save tokens)
            String dom = (String) ((JavascriptExecutor) driver)
                    .executeScript("return document.body.innerHTML;");
            if (dom.length() > DOM_TRIM) dom = dom.substring(0, DOM_TRIM);

            String prompt = String.format("""
                A Selenium test failed to find a UI element with key: "%s".
                
                Here is the current page HTML (truncated to %d chars):
                ---
                %s
                ---
                
                Based on the element key name and the HTML above, suggest the best CSS selector, 
                id, name, or xpath to locate this element.
                
                Respond ONLY with a JSON object — no explanation, no markdown:
                {"by": "css|id|name|xpath", "value": "your_locator_here"}
                """, locatorKey, DOM_TRIM, dom);

            String aiResponse = ClaudeClient.askForJson(prompt);
            System.out.println("[SmartElement] Claude response: " + aiResponse);

            Map<String, String> healedLoc = mapper.readValue(aiResponse, Map.class);
            By healedBy = buildBy(healedLoc.get("by"), healedLoc.get("value"));

            WebElement element = driver.findElement(healedBy);

            // ✅ Element found — log the healed locator for human review
            logHealedLocator(locatorKey, healedLoc);
            System.out.println("[SmartElement] ✅ HEALED: " + locatorKey
                    + " → by=" + healedLoc.get("by") + ", value=" + healedLoc.get("value"));
            return element;

        } catch (Exception healingFailed) {
            System.err.println("[SmartElement] ❌ Healing failed for: " + locatorKey
                    + " — " + healingFailed.getMessage());
            throw new RuntimeException("Element not found and self-healing failed for key: " + locatorKey,
                    originalError);
        }
    }

    // ─────────────────────────────────────────────
    //  Locator loading
    // ─────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static Map<String, String> loadLocator(String key) {
        try {
            File file = new File(ConfigReader.get("locators.file"));
            JsonNode root = mapper.readTree(file);
            JsonNode node = root.get(key);
            if (node == null) {
                throw new IllegalArgumentException("Locator key not found in locators.json: " + key);
            }
            Map<String, String> loc = new HashMap<>();
            loc.put("by",    node.get("by").asText());
            loc.put("value", node.get("value").asText());
            return loc;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load locator for key: " + key, e);
        }
    }

    // ─────────────────────────────────────────────
    //  Healing log writer
    // ─────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static void logHealedLocator(String key, Map<String, String> healedLoc) {
        try {
            File file = new File(ConfigReader.get("healed.locators.file"));
            Map<String, Object> log = file.exists() && file.length() > 0
                    ? mapper.readValue(file, Map.class)
                    : new HashMap<>();

            log.put(key, Map.of(
                    "healed_to",  healedLoc,
                    "timestamp",  LocalDateTime.now().toString(),
                    "note",       "Review and update locators.json with this value"
            ));

            file.getParentFile().mkdirs();
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, log);

        } catch (Exception e) {
            System.err.println("[SmartElement] Could not write healed locators log: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    //  By builder
    // ─────────────────────────────────────────────

    public static By buildBy(String by, String value){
        return switch (by.toLowerCase()) {
            case "id"    -> By.id(value);
            case "name"  -> By.name(value);
            case "css"   -> By.cssSelector(value);
            case "xpath" -> By.xpath(value);
            default      -> throw new IllegalArgumentException("Unsupported locator type: " + by);
        };
    }
}
