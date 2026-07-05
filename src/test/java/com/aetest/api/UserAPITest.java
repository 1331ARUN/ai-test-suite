package com.aetest.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("API Tests")
@Feature("User API")
public class UserAPITest {

    @Test(groups = "api")
    @Story("Valid login via API")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify POST /verifyLogin returns 200 for valid credentials")
    public void validLoginViaAPI() {
        Response response = UserAPI.verifyLogin(
            "test.api.user@aetest.com", "Test@1234"
        );
        // Note: 200 from API means valid login, 404 means user not found
        Assert.assertEquals(response.getStatusCode(), 200);
        System.out.println("[API] Login response: " + response.asString());
    }

    @Test(groups = "api")
    @Story("Invalid login via API")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify POST /verifyLogin returns 404 for invalid credentials")
    public void invalidLoginViaAPI() {
        Response response = UserAPI.verifyLogin("notexist@test.com", "wrongpass");
        String responseCode = response.jsonPath().getString("responseCode");
        Assert.assertEquals(responseCode, "404",
            "Invalid login should return responseCode 404");
    }

    @Test(groups = "api")
    @Story("Create and delete user lifecycle")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Create a new user account via API and then delete it")
    public void createAndDeleteUserTest() {
        String email = "lifecycle_" + System.currentTimeMillis() + "@aetest.com";
        String name  = "LifecycleUser";

        // Create
        Response createResp = UserAPI.createAccount(name, email, "Test@1234");
        Assert.assertEquals(createResp.getStatusCode(), 200);
        String createCode = createResp.jsonPath().getString("responseCode");
        Assert.assertEquals(createCode, "201", "Account creation should return 201");
        System.out.println("[API] Created user: " + email);

        // Verify user exists
        Response detailResp = UserAPI.getUserDetails(email);
        Assert.assertEquals(detailResp.getStatusCode(), 200);
        Assert.assertEquals(detailResp.jsonPath().getString("user.name"), name);

        // Delete
        Response deleteResp = UserAPI.deleteAccount(email, "Test@1234");
        String deleteCode = deleteResp.jsonPath().getString("responseCode");
        Assert.assertEquals(deleteCode, "200", "Account deletion should return 200");
        System.out.println("[API] Deleted user: " + email);
    }
}
