package automationexercise;

import static org.junit.jupiter.api.Assertions.*;

import base.BaseTest;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ContactAndSubscriptionTests extends BaseTest {

    @Test
    @DisplayName("TC06 - Contact Us Form")
    void tc06_contactUs() {
        open("/contact_us");
        assertTrue(isShown(By.xpath("//h2[contains(.,'Get In Touch')]"), 10));
        type(qa("name"), "Team Zero");
        type(qa("email"), "tz@mail.com");
        type(qa("subject"), "Test subject");
        type(qa("message"), "Hello from Selenium");
        Path file = tempFile(".txt", "attachment");
        driver.findElement(By.name("upload_file")).sendKeys(file.toString());
        click(qa("submit-button"));
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        assertTrue(text(By.cssSelector(".status.alert.alert-success"))
                .contains("Success! Your details have been submitted successfully."));
        click(By.xpath("//span[normalize-space()='Home']/parent::a"));
        wait.until(ExpectedConditions.urlToBe(BASE + "/"));
    }

    @Test
    @DisplayName("TC07 - Verify Test Cases Page")
    void tc07_testCasesPage() {
        open("/");
        click(By.cssSelector("ul.nav a[href='/test_cases']"));
        waitUrl("/test_cases");
    }

    @Test
    @DisplayName("TC10 - Verify Subscription in home page")
    void tc10_subscriptionHome() {
        open("/");
        js("window.scrollTo(0, document.body.scrollHeight);");
        assertTrue(text(By.cssSelector(".single-widget h2")).equalsIgnoreCase("Subscription"));
        type(By.id("susbscribe_email"), "tz@mail.com");
        click(By.id("subscribe"));
        assertTrue(text(By.id("success-subscribe")).contains("You have been successfully subscribed!"));
    }

    @Test
    @DisplayName("TC11 - Verify Subscription in Cart page")
    void tc11_subscriptionCart() {
        open("/");
        click(By.cssSelector("ul.nav a[href='/view_cart']"));
        js("window.scrollTo(0, document.body.scrollHeight);");
        assertTrue(text(By.cssSelector(".single-widget h2")).equalsIgnoreCase("Subscription"));
        type(By.id("susbscribe_email"), "tz@mail.com");
        click(By.id("subscribe"));
        assertTrue(text(By.id("success-subscribe")).contains("You have been successfully subscribed!"));
    }

    @Test
    @DisplayName("NEG05 - Subscription with invalid email is rejected")
    void neg05_subscriptionInvalidEmail() {
        open("/");
        js("window.scrollTo(0, document.body.scrollHeight);");
        type(By.id("susbscribe_email"), "not-an-email");
        click(By.id("subscribe"));
        assertFalse(isShown(By.id("success-subscribe"), 3));
    }

    @Test
    @DisplayName("NEG06 - Contact Us with empty fields is rejected")
    void neg06_contactEmpty() {
        open("/contact_us");
        click(qa("submit-button"));
        assertTrue(driver.getCurrentUrl().contains("/contact_us"));
        assertFalse(isShown(By.cssSelector(".status.alert.alert-success"), 2));
    }
}
