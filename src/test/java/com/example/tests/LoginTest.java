package com.example.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Script 1 (CI group: suite1) - https://the-internet.herokuapp.com/login
 */
public class LoginTest extends BaseTest {

    @Test(groups = "suite1")
    public void validLoginSucceeds() {
        driver.get(BASE_URL + "/login");
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebElement flash = driver.findElement(By.id("flash"));
        Assert.assertTrue(flash.getText().contains("You logged into a secure area"));
    }

    @Test(groups = "suite1")
    public void invalidLoginFails() {
        driver.get(BASE_URL + "/login");
        driver.findElement(By.id("username")).sendKeys("invalidUser");
        driver.findElement(By.id("password")).sendKeys("wrongPassword");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebElement flash = driver.findElement(By.id("flash"));
        Assert.assertTrue(flash.getText().contains("Your username is invalid"));
    }
}
