package com.aetest.ai;

import com.aetest.utils.DriverManager;
import com.aetest.utils.ScreenshotUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * FailureTriager — AI-powered TestNG listener that auto-analyzes test failures.
 *
 * When any test fails, this listener:
 *   1. Captures a screenshot
 *   2. Sends stack trace + test name to Claude
 *   3. Claude classifies the failure and drafts a bug report
 *   4. Logs everything to reports/triage_report.json
 *
 * Register in testng.xml:
 *   <listeners><listener class-name="com.aetest.ai.FailureTriager"/></listeners>
 */
public class FailureTriager implements ITestListener {

    private static final ObjectMapper mapper       = new ObjectMapper();
    private static final String       TRIAGE_FILE  = "reports/triage_report.json";
    private static final int          TRACE_LIMIT  = 600;

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("\n[FailureTriager] 🔍 Analyzing failure: " + result.getName());

        try {
            // 1 - Screenshot
            String screenshotPath = null;
            try {
                screenshotPath = ScreenshotUtil.capture(DriverManager.getDriver(), result.getName());
            } catch (Exception e) {
                System.out.println("[FailureTriager] Screenshot skipped (no driver): " + e.getMessage());
            }

            // 2 - Extract stack trace (trimmed)
            String stackTrace = Arrays.stream(result.getThrowable().getStackTrace())
                    .map(StackTraceElement::toString)
                    .limit(10)
                    .reduce("", (a, b) -> a + "\n" + b);

            String errorMessage = result.getThrowable().getMessage();
            if (errorMessage != null && errorMessage.length() > TRACE_LIMIT) {
                errorMessage = errorMessage.substring(0, TRACE_LIMIT);
            }

            // 3 - Ask Claude to triage
            String prompt = String.format("""
                A Selenium automated test failed. Analyze and classify the failure.
                
                Test Name: %s
                Error Message: %s
                Stack Trace (top 10 frames):
                %s
                
                Classify this failure and respond ONLY as a JSON object — no explanation, no markdown:
                {
                  "failureType": "locator_issue|real_bug|test_data_issue|environment_flake|assertion_failure",
                  "confidence": "high|medium|low",
                  "reasoning": "one sentence explanation",
                  "bugTitle": "short Jira-style bug title",
                  "reproSteps": "1. Step one\\n2. Step two\\n3. Step three",
                  "severity": "critical|major|minor|trivial",
                  "recommendation": "what the developer or tester should do next"
                }
                """, result.getName(), errorMessage, stackTrace);

            String aiResponse = ClaudeClient.askForJson(prompt);
            Map<String, Object> verdict = mapper.readValue(aiResponse, Map.class);

            // 4 - Print triage result
            System.out.println("\n╔══════════════════════════════════════");
            System.out.println("║ 🤖 AI TRIAGE RESULT");
            System.out.println("╠══════════════════════════════════════");
            System.out.println("║ Test       : " + result.getName());
            System.out.println("║ Type       : " + verdict.get("failureType"));
            System.out.println("║ Severity   : " + verdict.get("severity"));
            System.out.println("║ Confidence : " + verdict.get("confidence"));
            System.out.println("║ Bug Title  : " + verdict.get("bugTitle"));
            System.out.println("║ Reasoning  : " + verdict.get("reasoning"));
            System.out.println("║ Next Step  : " + verdict.get("recommendation"));
            System.out.println("╚══════════════════════════════════════\n");

            // 5 - Write to triage report file
            writeTriageLog(result.getName(), verdict, screenshotPath);

        } catch (Exception e) {
            System.err.println("[FailureTriager] Triage error: " + e.getMessage());
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("[Test] ▶ Starting: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[Test] ✅ Passed: " + result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[Test] ⏭ Skipped: " + result.getName());
    }

    // ─────────────────────────────────────────────
    //  Triage log writer
    // ─────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void writeTriageLog(String testName, Map<String, Object> verdict, String screenshotPath) {
        try {
            Files.createDirectories(Paths.get("reports"));
            File file = new File(TRIAGE_FILE);

            List<Map<String, Object>> allReports = file.exists() && file.length() > 0
                    ? mapper.readValue(file, List.class)
                    : new ArrayList<>();

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("testName",      testName);
            entry.put("timestamp",     LocalDateTime.now().toString());
            entry.put("failureType",   verdict.get("failureType"));
            entry.put("severity",      verdict.get("severity"));
            entry.put("confidence",    verdict.get("confidence"));
            entry.put("bugTitle",      verdict.get("bugTitle"));
            entry.put("reproSteps",    verdict.get("reproSteps"));
            entry.put("reasoning",     verdict.get("reasoning"));
            entry.put("recommendation",verdict.get("recommendation"));
            entry.put("screenshot",    screenshotPath);

            allReports.add(entry);
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, allReports);

        } catch (Exception e) {
            System.err.println("[FailureTriager] Could not write triage log: " + e.getMessage());
        }
    }
}
