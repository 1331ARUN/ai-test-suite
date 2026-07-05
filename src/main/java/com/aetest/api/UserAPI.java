package com.aetest.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserAPI extends ApiClient {

    public static Response verifyLogin(String email, String password) {
        return given()
                .formParam("email",    email)
                .formParam("password", password)
                .when()
                .post("/verifyLogin")
                .then()
                .extract().response();
    }

    public static Response createAccount(String name, String email, String password) {
        return given()
                .formParam("name",      name)
                .formParam("email",     email)
                .formParam("password",  password)
                .formParam("title",     "Mr")
                .formParam("birth_date","10")
                .formParam("birth_month","August")
                .formParam("birth_year","1998")
                .formParam("firstname", name)
                .formParam("lastname",  "Test")
                .formParam("company",   "TestCorp")
                .formParam("address1",  "123 Test Street")
                .formParam("address2",  "Apt 1")
                .formParam("country",   "India")
                .formParam("zipcode",   "600001")
                .formParam("state",     "Tamil Nadu")
                .formParam("city",      "Chennai")
                .formParam("mobile_number", "9999999999")
                .when()
                .post("/createAccount")
                .then()
                .extract().response();
    }

    public static Response deleteAccount(String email, String password) {
        return given()
                .formParam("email",    email)
                .formParam("password", password)
                .when()
                .delete("/deleteAccount")
                .then()
                .extract().response();
    }

    public static Response getUserDetails(String email) {
        return given()
                .queryParam("email", email)
                .when()
                .get("/getUserDetailByEmail")
                .then()
                .extract().response();
    }
}
