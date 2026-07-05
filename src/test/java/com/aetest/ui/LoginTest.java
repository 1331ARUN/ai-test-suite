package com.aetest.ui;

import com.aetest.BaseTest;
import com.aetest.pages.LoginPage;
import com.aetest.utils.ConfigReader;
import com.aetest.utils.DriverManager;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("UI Tests")
@Feature("Login")
public class


LoginTest extends BaseTest {

    @Test(groups = "ui")
    @Story("Valid login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify a registered user can log in successfully")
    public void validLoginTest() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.loginWith(
            ConfigReader.get("test.user.email"),
            ConfigReader.get("test.user.password")
        );
        Assert.assertTrue(loginPage.isLoggedIn(), "User should be logged in after valid credentials");
    }

    @Test(groups = "ui")
    @Story("Invalid login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify login fails with incorrect credentials")
    public void invalidLoginTest() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.loginWith("wrong@email.com", "wrongpassword");
        Assert.assertTrue(
            DriverManager.getDriver().getPageSource().contains("Your email or password is incorrect"),
            "Error message should be shown for invalid credentials"
        );
    }

    @Test(groups = "ui")
    @Story("Empty credentials login")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify login page handles empty credentials gracefully")
    public void emptyCredentialsLoginTest() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.loginWith("", "");
        // Should stay on login page
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page for empty credentials");
    }
}
