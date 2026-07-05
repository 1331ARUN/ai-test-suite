package com.aetest.api;

import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class ProductsAPI extends ApiClient {

    public static Response getAllProducts() {
        return given()
                .when()
                .get("/productsList")
                .then()
                .extract().response();
    }

    public static Response getAllBrands() {
        return given()
                .when()
                .get("/brandsList")
                .then()
                .extract().response();
    }

    public static Response searchProduct(String productName) {
        return given()
                .formParam("search_product", productName)
                .when()
                .post("/searchProduct")
                .then()
                .extract().response();
    }

    // POST on productsList should return 405 (method not allowed) — used in negative tests
    public static Response postToProductsList() {
        return given()
                .when()
                .post("/productsList")
                .then()
                .extract().response();
    }

    // GET on searchProduct should return 405 — used in negative tests
    public static Response getSearchProduct() {
        return given()
                .when()
                .get("/searchProduct")
                .then()
                .extract().response();
    }
}
