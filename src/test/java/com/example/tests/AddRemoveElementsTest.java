package com.example.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Script 4 (CI group: suite4) - https://the-internet.herokuapp.com/add_remove_elements/
 */
public class AddRemoveElementsTest extends BaseTest {

    @Test(groups = "suite4")
    public void addingElementsIncreasesCount() {
        driver.get(BASE_URL + "/add_remove_elements/");
        driver.findElement(By.xpath("//button[text()='Add Element']")).click();
        driver.findElement(By.xpath("//button[text()='Add Element']")).click();

        List<WebElement> deleteButtons = driver.findElements(By.className("added-manually"));
        Assert.assertEquals(deleteButtons.size(), 2);
    }

    @Test(groups = "suite4")
    public void removingElementDecreasesCount() {
        driver.get(BASE_URL + "/add_remove_elements/");
        driver.findElement(By.xpath("//button[text()='Add Element']")).click();
        driver.findElement(By.className("added-manually")).click();

        List<WebElement> deleteButtons = driver.findElements(By.className("added-manually"));
        Assert.assertEquals(deleteButtons.size(), 0);
    }
}
