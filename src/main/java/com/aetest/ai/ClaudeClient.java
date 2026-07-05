package com.aetest.ai;

import com.aetest.utils.ConfigReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
public class ClaudeClient {

        private static final String API_KEY = ConfigReader.get("gemini.api.key");
        private static final String API_URL =
                "https://generativelanguage.googleapis.com/v1beta/models/" +
                        "gemini-2.5-flash-lite:generateContent?key=" + API_KEY;

        private static final OkHttpClient httpClient = new OkHttpClient.Builder()
                .callTimeout(java.time.Duration.ofSeconds(60))
                .build();

        private static final ObjectMapper mapper = new ObjectMapper();

        public static String ask(String prompt) throws Exception {
            String requestBody = String.format("""
            {
              "contents": [{"parts": [{"text": %s}]}]
            }
            """, mapper.writeValueAsString(prompt));

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, MediaType.parse("application/json")))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                String json = response.body().string();
                return mapper.readTree(json)
                        .get("candidates").get(0)
                        .get("content").get("parts").get(0)
                        .get("text").asText();
            }
        }

        public static String askForJson(String prompt) throws Exception {
            String raw = ask(prompt);
            return raw.replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*", "")
                    .trim();
        }
    }

