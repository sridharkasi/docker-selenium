package com.example.tests;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * Captures one screenshot per test and appends a row describing it to a per-suite
 * results file. ReportMerger later combines every suite's results file into a
 * single HTML report. Registered via META-INF/services so it runs regardless of
 * whether a suite is launched through testng.xml or Surefire's classpath auto-detection.
 */
public class ScreenshotListener implements ITestListener {

    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");
    private static final Path REPORT_DIR = Paths.get("target", "test-reports");
    // Set by the CI containers (-e TEST_GROUP=suiteN); falls back for plain local "mvn test" runs.
    private static final String SUITE = System.getenv().getOrDefault("TEST_GROUP", "local");

    @Override
    public void onTestSuccess(ITestResult result) {
        record(result, "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        record(result, "FAIL");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        record(result, "SKIP");
    }

    private void record(ITestResult result, String status) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String methodName = result.getMethod().getMethodName();
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String screenshotFile = takeScreenshot(result, className, methodName);
        appendRow(className, methodName, status, durationMs, screenshotFile);
    }

    private String takeScreenshot(ITestResult result, String className, String methodName) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseTest)) {
            return "";
        }
        WebDriver driver = ((BaseTest) instance).driver;
        if (!(driver instanceof TakesScreenshot)) {
            return "";
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            String fileName = SUITE + "__" + className + "." + methodName + ".png";
            Files.write(SCREENSHOT_DIR.resolve(fileName), png);
            return fileName;
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }

    private synchronized void appendRow(String className, String methodName, String status,
                                         long durationMs, String screenshotFile) {
        try {
            Files.createDirectories(REPORT_DIR);
            Path resultsFile = REPORT_DIR.resolve("results-" + SUITE + ".txt");
            String row = String.join("|||", SUITE, className, methodName, status,
                    String.valueOf(durationMs), screenshotFile) + System.lineSeparator();
            Files.write(resultsFile, row.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write test report row", e);
        }
    }
}
