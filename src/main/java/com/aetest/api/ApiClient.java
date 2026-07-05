package com.aetest.api;

import com.aetest.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class ApiClient {

    static {
        RestAssured.baseURI = ConfigReader.get("api.base.url");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected static RequestSpecification baseRequest() {
        return given()
                .header("Content-Type", "application/x-www-form-urlencoded");
    }

    protected static RequestSpecification jsonRequest() {
        return given()
                .header("Content-Type", "application/json");
    }

    public static Response get(String endpoint) {
        return baseRequest().when().get(endpoint);
    }

    public static Response post(String endpoint, Object body) {
        return jsonRequest().body(body).when().post(endpoint);
    }
}
