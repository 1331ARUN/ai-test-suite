package com.aetest.pages;

import org.openqa.selenium.*;
import java.util.List;

public class CartPage extends BasePage {

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToCart() {
        navigateTo("/view_cart");
    }

    public int getCartItemCount() {
        List<WebElement> items = driver.findElements(
            com.aetest.ai.SmartElement.buildBy("css", ".cart_info tbody tr"));
        return items.size();
    }

    public boolean isCartEmpty() {
        return getCartItemCount() == 0;
    }

    public void proceedToCheckout() {
        navigateToCart();
        click("checkout_button");
    }

    public String getCartTotal() {
        List<WebElement> prices = driver.findElements(
            com.aetest.ai.SmartElement.buildBy("css", ".cart_total_price"));
        return prices.isEmpty() ? "0" : prices.get(prices.size() - 1).getText();
    }
}
