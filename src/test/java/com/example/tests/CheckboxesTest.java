package com.example.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Script 2 (CI group: suite2) - https://the-internet.herokuapp.com/checkboxes
 */
public class CheckboxesTest extends BaseTest {

    @Test(groups = "suite2")
    public void togglingFirstCheckboxChangesState() {
        driver.get(BASE_URL + "/checkboxes");
        List<WebElement> checkboxes = driver.findElements(By.cssSelector("#checkboxes input"));
        Assert.assertEquals(checkboxes.size(), 2);

        boolean firstBefore = checkboxes.get(0).isSelected();
        checkboxes.get(0).click();
        Assert.assertNotEquals(checkboxes.get(0).isSelected(), firstBefore);
    }

    @Test(groups = "suite2")
    public void secondCheckboxStartsChecked() {
        driver.get(BASE_URL + "/checkboxes");
        List<WebElement> checkboxes = driver.findElements(By.cssSelector("#checkboxes input"));
        Assert.assertTrue(checkboxes.get(1).isSelected());
    }
}
