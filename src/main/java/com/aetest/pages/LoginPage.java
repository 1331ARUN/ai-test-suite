package com.aetest.pages;

import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver) {
        super(driver);
        navigateTo("/login");
    }

    public void loginWith(String email, String password) {
        type("login_email",    email);
        type("login_password", password);
        click("login_button");
    }

    public void signupWith(String name, String email) {
        type("signup_name",   name);
        type("signup_email",  email);
        click("signup_button");
    }

    public boolean isLoggedIn() {
        return isDisplayed("logged_in_text");
    }

    public boolean isLoginPageDisplayed() {
        return driver.getCurrentUrl().contains("/login");
    }
}
