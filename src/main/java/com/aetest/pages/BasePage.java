package com.aetest.pages;

import com.aetest.ai.SmartElement;
import com.aetest.utils.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected WebDriver     driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    // Smart-locate (AI healing enabled)
    protected WebElement find(String locatorKey) {
        return SmartElement.locate(driver, locatorKey);
    }

    protected void click(String locatorKey) {
        waitForClickable(locatorKey).click();
    }

    protected void type(String locatorKey, String text) {
        WebElement el = waitForVisible(locatorKey);
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(String locatorKey) {
        return waitForVisible(locatorKey).getText();
    }

    protected boolean isDisplayed(String locatorKey) {
        try {
            return find(locatorKey).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected WebElement waitForVisible(String locatorKey) {
        WebElement el = find(locatorKey);
        return wait.until(ExpectedConditions.visibilityOf(el));
    }

    protected WebElement waitForClickable(String locatorKey) {
        WebElement el = find(locatorKey);
        return wait.until(ExpectedConditions.elementToBeClickable(el));
    }

    protected void navigateTo(String path) {
        driver.get(ConfigReader.get("base.url") + path);
    }
}
