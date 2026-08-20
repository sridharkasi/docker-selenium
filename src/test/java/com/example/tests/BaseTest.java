package com.example.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Common headless Chrome setup/teardown shared by every test class.
 */
public abstract class BaseTest {

    protected static final String BASE_URL = "https://the-internet.herokuapp.com";

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        System.out.println("[BaseTest] setUp() starting on instance " + System.identityHashCode(this));
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-extensions");
        options.addArguments("--window-size=1920,1080");
        // Chrome 111+ rejects CDP connections without an explicit allow-list, which
        // otherwise makes session creation fail silently in headless/container runs.
        options.addArguments("--remote-allow-origins=*");
        try {
            driver = new ChromeDriver(options);
        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to start ChromeDriver: " + e.getMessage(), e);
        }
        System.out.println("[BaseTest] setUp() finished, driver=" + driver + " on instance " + System.identityHashCode(this));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
