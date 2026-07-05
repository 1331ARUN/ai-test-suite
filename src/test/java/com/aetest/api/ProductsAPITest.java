package com.aetest.api;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("API Tests")
@Feature("Products API")
public class ProductsAPITest {

    @Test(groups = "api")
    @Story("Get all products")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify GET /productsList returns 200 and a non-empty list")
    public void getAllProductsTest() {
        Response response = ProductsAPI.getAllProducts();
        Assert.assertEquals(response.getStatusCode(), 200);

        String responseCode = response.jsonPath().getString("responseCode");
        Assert.assertEquals(responseCode, "200");

        int productCount = response.jsonPath().getList("products").size();
        Assert.assertTrue(productCount > 0, "Products list should not be empty");
        System.out.println("[API] Total products found: " + productCount);
    }

    @Test(groups = "api")
    @Story("Get all brands")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /brandsList returns 200 and a non-empty brand list")
    public void getAllBrandsTest() {
        Response response = ProductsAPI.getAllBrands();
        Assert.assertEquals(response.getStatusCode(), 200);

        int brandCount = response.jsonPath().getList("brands").size();
        Assert.assertTrue(brandCount > 0, "Brands list should not be empty");
        System.out.println("[API] Total brands found: " + brandCount);
    }

    @Test(groups = "api")
    @Story("Search product")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify POST /searchProduct returns matching products for valid query")
    public void searchProductTest() {
        Response response = ProductsAPI.searchProduct("Top");
        Assert.assertEquals(response.getStatusCode(), 200);

        String responseCode = response.jsonPath().getString("responseCode");
        Assert.assertEquals(responseCode, "200");

        int resultCount = response.jsonPath().getList("products").size();
        Assert.assertTrue(resultCount > 0, "Search should return at least one result for 'Top'");
    }

    @Test(groups = "api")
    @Story("Invalid HTTP method on products")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify POST on /productsList returns 405 Method Not Allowed")
    public void postOnProductsListShouldReturn405() {
        Response response = ProductsAPI.postToProductsList();
        String responseCode = response.jsonPath().getString("responseCode");
        Assert.assertEquals(responseCode, "405",
            "POST on /productsList should return response code 405");
    }

    @Test(groups = "api")
    @Story("Search with empty keyword")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify search with empty string handles gracefully")
    public void searchWithEmptyKeyword() {
        Response response = ProductsAPI.searchProduct("");
        Assert.assertEquals(response.getStatusCode(), 200,
            "Empty search should still return 200");
    }
}
