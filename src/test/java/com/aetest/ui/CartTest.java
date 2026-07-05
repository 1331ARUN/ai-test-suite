package com.aetest.ui;

import com.aetest.BaseTest;
import com.aetest.pages.*;
import com.aetest.utils.ConfigReader;
import com.aetest.utils.DriverManager;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("UI Tests")
@Feature("Cart")
public class CartTest extends BaseTest {

    @Test(groups = "ui")
    @Story("Add to cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify a product can be added to cart and appears in cart page")
    public void addProductToCartTest() {
        // Login first
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.loginWith(
            ConfigReader.get("test.user.email"),
            ConfigReader.get("test.user.password")
        );

        // Add product
        ProductListPage products = new ProductListPage(DriverManager.getDriver());
        products.addFirstProductToCart();

        // Verify cart has items
        CartPage cart = new CartPage(DriverManager.getDriver());
        cart.navigateToCart();
        Assert.assertTrue(cart.getCartItemCount() > 0, "Cart should have at least one item");
    }

    @Test(groups = "ui")
    @Story("Search and add to cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Search for a product and add it to cart")
    public void searchAndAddToCartTest() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.loginWith(
            ConfigReader.get("test.user.email"),
            ConfigReader.get("test.user.password")
        );

        ProductListPage products = new ProductListPage(DriverManager.getDriver());
        products.searchAndAddToCart("Top");

        CartPage cart = new CartPage(DriverManager.getDriver());
        cart.navigateToCart();
        Assert.assertFalse(cart.isCartEmpty(), "Cart should not be empty after adding a product");
    }
}
