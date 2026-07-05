package com.aetest.hybrid;

import com.aetest.BaseTest;
import com.aetest.api.UserAPI;
import com.aetest.pages.*;
import com.aetest.utils.DriverManager;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Hybrid Tests")
@Feature("End-to-End Order Flow")
public class OrderFlowTest extends BaseTest {

    /**
     * The flagship hybrid test:
     * 1. Create user via API     (faster than UI signup)
     * 2. Login via UI            (tests actual UI login)
     * 3. Add product via UI      (tests cart flow)
     * 4. Checkout via UI         (tests payment flow)
     * 5. Delete user via API     (cleanup without UI navigation)
     */
    @Test(groups = {"ui", "hybrid"})
    @Story("Full order placement flow")
    @Severity(SeverityLevel.BLOCKER)
    @Description("E2E: API creates user → UI logs in → UI adds to cart → UI checks out → API cleans up")
    public void hybridOrderPlacementTest() {
        String email    = "hybrid_" + System.currentTimeMillis() + "@aetest.com";
        String password = "Test@1234";
        String name     = "HybridUser";

        // ── Step 1: Create user via API ──────────────────────
        Allure.step("Step 1: Create user via API");
        Response createResp = UserAPI.createAccount(name, email, password);
        Assert.assertEquals(
            createResp.jsonPath().getString("responseCode"), "201",
            "User creation via API failed"
        );
        System.out.println("[Hybrid] ✅ User created via API: " + email);

        // ── Step 2: Login via UI ──────────────────────────────
        Allure.step("Step 2: Login via UI");
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.loginWith(email, password);
        Assert.assertTrue(loginPage.isLoggedIn(), "UI login failed");
        System.out.println("[Hybrid] ✅ Logged in via UI");

        // ── Step 3: Add product to cart via UI ───────────────
        Allure.step("Step 3: Add product to cart");
        ProductListPage products = new ProductListPage(DriverManager.getDriver());
        products.addFirstProductToCart();

        CartPage cart = new CartPage(DriverManager.getDriver());
        cart.navigateToCart();
        Assert.assertFalse(cart.isCartEmpty(), "Cart should have items");
        System.out.println("[Hybrid] ✅ Product added to cart, items: " + cart.getCartItemCount());

        // ── Step 4: Checkout via UI ───────────────────────────
        Allure.step("Step 4: Proceed to checkout and place order");
        cart.proceedToCheckout();

        CheckoutPage checkout = new CheckoutPage(DriverManager.getDriver());
        checkout.completeCheckout(
            "Hybrid User", "4111111111111111", "123", "12", "2027"
        );
        Assert.assertTrue(checkout.isOrderPlaced(), "Order confirmation page should be displayed");
        System.out.println("[Hybrid] ✅ Order placed successfully");

        // ── Step 5: Cleanup via API ────────────────────────────
        Allure.step("Step 5: Delete user via API (cleanup)");
        Response deleteResp = UserAPI.deleteAccount(email, password);
        Assert.assertEquals(
            deleteResp.jsonPath().getString("responseCode"), "200",
            "User deletion via API failed"
        );
        System.out.println("[Hybrid] ✅ User deleted via API — test complete");
    }
}
