package stepDefinition;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import base.DriverFactory;
import io.cucumber.java.en.*;
import utils.AppLogger;
import utils.ConfigReader;

public class PaymentPageSteps {

    private WebDriver driver;
    private WebDriverWait wait;
    By proceedPaymentBtn =By.xpath("//input[@id='form' and @value='Proceed']");
    By paypalBtn = By.id("buttons-container"); 
    By debitCardBtn = By.id("createAccount");
    ConfigReader readprop=new ConfigReader();
    @Given("user is on the Invoice page")
    public void onInvoicePage() {
    	driver= DriverFactory.getDriver();
    	driver.get(readprop.getProperty("invoice.url"));
    	AppLogger.info("✅ User opened Invoice page: " + driver.getCurrentUrl());
	      
    }

    @When("user proceeds to PayPal payment")
    public void proceedPayment() {
    	
    	try {
            // Click Proceed button
            driver.findElement(proceedPaymentBtn).click();

            // Wait until URL contains 'paypal'
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.urlContains("paypal"));

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("paypal"),
                    "❌ Not redirected to PayPal. Current URL: " + currentUrl);

            AppLogger.info("✅ Redirected to PayPal page: " + currentUrl);

        } catch (Exception e) {
            throw new RuntimeException("❌ Failed to proceed to PayPal: " + e.getMessage(), e);
        }
    }
    

    @When("user chooses {string}")
    public void choosePaymentOption(String option) {
    	
        driver.findElement(paypalBtn).click();

        // Switch to PayPal window
        for (String winHandle : driver.getWindowHandles()) {
            driver.switchTo().window(winHandle);
        }

        if (option.equalsIgnoreCase("Pay with Debit/Credit Card")) {
            driver.findElement(debitCardBtn).click();
        }
    }

    @When("user enters invalid card details")
    public void enterInvalidCardDetails() {
        driver.findElement(By.id("cardNumber")).sendKeys("4111111111111111"); // fake Visa
        driver.findElement(By.id("expiryDate")).sendKeys("01/20"); // expired
        driver.findElement(By.id("cvv")).sendKeys("123");
        driver.findElement(By.id("billingName")).sendKeys("Test User");

        driver.findElement(By.id("submitPayment")).click(); // update locator
    }

    @Then("payment should fail and booking must not be confirmed")
    public void verifyFailure() {
        boolean errorDisplayed = driver.findElement(By.xpath("//*[contains(text(),'declined') or contains(text(),'failed')]")).isDisplayed();
        Assert.assertTrue(errorDisplayed, "❌ Payment failure message not found");
    }
}
