package com.aetest.ui;

import com.aetest.BaseTest;
import com.aetest.ai.TestDataGenerator;
import com.aetest.api.ProductsAPI;
import com.aetest.pages.ProductListPage;
import com.aetest.utils.DriverManager;
import io.qameta.allure.*;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

@Epic("AI Tests")
@Feature("AI-Generated Test Data")
public class AIGeneratedSearchTest extends BaseTest {

    private static Object[][] aiTestCases;

    @BeforeClass(alwaysRun = true)
    public static void generateAITestData() {

        System.out.println("[AI] Generating edge case test data...");

        try {

            String productListSample = ProductsAPI.getAllProducts().asString();

            List<Map<String, Object>> cases =
                    TestDataGenerator.generateSearchTestData(productListSample);

            if (cases == null || cases.isEmpty()) {
                throw new RuntimeException("AI returned no test cases.");
            }

            aiTestCases = cases.stream()
                    .map(c -> new Object[]{
                            c.get("input"),
                            c.get("expectedBehavior"),
                            c.get("type"),
                            c.get("category")
                    })
                    .toArray(Object[][]::new);

            System.out.println("[AI] Generated " + aiTestCases.length + " cases");

        } catch (Exception e) {

            System.out.println("[AI] Generation failed:");
            e.printStackTrace();

            // fallback test data
            aiTestCases = new Object[][]{
                    {"Top", "Valid search", "positive", "fallback"},
                    {"", "Empty search", "negative", "fallback"},
                    {"@@@@", "Special chars", "negative", "fallback"}
            };
        }
    }
    @DataProvider(name = "aiSearchCases")
    public Object[][] getAITestCases() {

        if (aiTestCases == null || aiTestCases.length == 0) {

            return new Object[][]{
                    {"Top", "Valid search", "positive", "fallback"}
            };

        }

        return aiTestCases;
    }

    @Test(dataProvider = "aiSearchCases", groups = "ui")
    @Story("AI-generated search edge cases")
    @Severity(SeverityLevel.NORMAL)
    @Description("Runs AI-generated edge case inputs against the product search feature")
    public void aiSearchEdgeCaseTest(
            Object input, Object expectedBehavior, Object type, Object category) {

        System.out.printf("[AI Test] Category: %-20s | Type: %-8s | Input: %s%n",
                category, type, input);

        ProductListPage products = new ProductListPage(DriverManager.getDriver());

        // Execute search — AI-generated inputs may produce 0 results (negative cases)
        // The test just verifies the app doesn't crash/throw errors
        try {
            products.searchFor(String.valueOf(input));
            System.out.printf("[AI Test] ✅ Search handled gracefully | Results: %d%n",
                    products.getSearchResultCount());
        } catch (Exception e) {
            System.err.printf("[AI Test] ❌ Exception on input '%s': %s%n", input, e.getMessage());
            throw e;
        }
    }
}
