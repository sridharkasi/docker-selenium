package com.example.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Script 3 (CI group: suite3) - https://the-internet.herokuapp.com/dropdown
 */
@Test(groups = "suite3")
public class DropdownTest extends BaseTest {

    @Test
    public void selectingOption1UpdatesDropdown() {
        driver.get(BASE_URL + "/dropdown");
        Select dropdown = new Select(driver.findElement(By.id("dropdown")));
        dropdown.selectByValue("1");
        Assert.assertEquals(dropdown.getFirstSelectedOption().getText(), "Option 1");
    }

    @Test
    public void selectingOption2UpdatesDropdown() {
        driver.get(BASE_URL + "/dropdown");
        Select dropdown = new Select(driver.findElement(By.id("dropdown")));
        dropdown.selectByValue("2");
        Assert.assertEquals(dropdown.getFirstSelectedOption().getText(), "Option 2");
    }
}
