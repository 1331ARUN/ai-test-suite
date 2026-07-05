package com.aetest.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import com.aetest.ai.SmartElement;
import java.util.List;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
public class ProductListPage extends BasePage {

    public ProductListPage(WebDriver driver) {
        super(driver);
    }

    public void searchFor(String keyword) {

        navigateTo("/products");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("search_product")));

        driver.findElement(By.id("search_product")).clear();
        driver.findElement(By.id("search_product")).sendKeys(keyword);

        driver.findElement(By.id("submit_search")).click();
    }

    public int getSearchResultCount() {
        List<WebElement> results = driver.findElements(
            com.aetest.ai.SmartElement.buildBy("css", ".productinfo"));
        return results.size();
    }

    public boolean hasResults() {
        return getSearchResultCount() > 0;
    }

    public void addFirstProductToCart() {

        navigateTo("/products");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Wait until product cards are visible
        List<WebElement> products = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.cssSelector(".product-image-wrapper")));

        if (products.isEmpty()) {
            throw new RuntimeException("No products found on Products page.");
        }

        WebElement firstProduct = products.get(0);

        // Scroll to product
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                firstProduct);

        // Hover over first product
        new Actions(driver)
                .moveToElement(firstProduct)
                .pause(Duration.ofMillis(500))
                .perform();

        // Find Add to Cart button inside first product
        WebElement addBtn = firstProduct.findElement(
                By.cssSelector(".add-to-cart"));

        // Wait until clickable
        wait.until(ExpectedConditions.elementToBeClickable(addBtn));

        // Click using JavaScript (more reliable for hidden overlays)
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", addBtn);

        WebElement continueShopping = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button.close-modal")));

        continueShopping.click();
    }
    public void searchAndAddToCart(String keyword) {
        searchFor(keyword);
        addFirstProductToCart();
    }
}
