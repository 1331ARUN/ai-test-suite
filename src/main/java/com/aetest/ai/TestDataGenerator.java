package com.aetest.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/**
 * TestDataGenerator — uses Claude to auto-generate edge case test data.
 *
 * Instead of manually writing dozens of boundary cases,
 * this class asks the LLM to generate realistic + edge inputs
 * based on the feature context and real API data.
 */
public class TestDataGenerator {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Generate edge case test data for a given feature.
     *
     * @param feature     What is being tested (e.g., "product search", "user signup email field")
     * @param contextData Optional real data from the API for grounding (can be empty string)
     * @return List of maps: [{input, expectedBehavior, type (positive|negative|boundary)}]
     */
    public static List<Map<String, Object>> generateEdgeCases(
            String feature, String contextData) throws Exception {

        String prompt = String.format("""
            You are a senior QA engineer generating test data for an e-commerce application.
            
            Feature under test: "%s"
            Real API data sample for context (may be empty):
            %s
            
            Generate exactly 6 test cases covering: positive, negative, and boundary scenarios.
            Include edge cases like: empty input, special characters, SQL injection strings, 
            very long strings, unicode, numeric boundaries.
            
            Respond ONLY with a valid JSON array — no explanation, no markdown:
            [
              {
                "input": "test input value",
                "expectedBehavior": "what the system should do",
                "type": "positive|negative|boundary",
                "category": "short label like empty_input|special_chars|sql_injection|unicode|boundary"
              }
            ]
            """, feature, contextData.length() > 800 ? contextData.substring(0, 800) : contextData);

        String jsonResponse = ClaudeClient.askForJson(prompt);
        System.out.println("[TestDataGenerator] Generated cases for: " + feature);

        return mapper.readValue(jsonResponse, new TypeReference<>() {});
    }

    /**
     * Generate invalid email addresses for signup/login form testing.
     */
    public static List<String> generateInvalidEmails() throws Exception {
        String prompt = """
            Generate a JSON array of 8 invalid email addresses for testing email validation
            on a web form. Cover: missing @, missing domain, spaces, special chars, too long,
            double @, empty, only whitespace.
            
            Respond ONLY with a JSON array of strings:
            ["invalid1", "invalid2", ...]
            """;

        String jsonResponse = ClaudeClient.askForJson(prompt);
        return mapper.readValue(jsonResponse, new TypeReference<>() {});
    }

    /**
     * Generate search terms to test the product search feature.
     */
    public static List<Map<String, Object>> generateSearchTestData(
            String productListSample) throws Exception {

        return generateEdgeCases("product search input field", productListSample);
    }
}
