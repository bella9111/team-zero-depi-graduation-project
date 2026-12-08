package automationexercise;

import static org.junit.jupiter.api.Assertions.*;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

public class ScrollTests extends BaseTest {

    private static final By HERO = By.xpath(
            "//h2[contains(text(),'Full-Fledged practice website for Automation Engineers')]");

    private void waitAtTop() {
        wait.until(d -> ((Number) js("return window.pageYOffset;")).longValue() < 100);
    }

    @Test
    @DisplayName("TC25 - Scroll Up using Arrow button and Scroll Down")
    void tc25_scrollWithArrow() {
        open("/");
        js("window.scrollTo(0, document.body.scrollHeight);");
        assertTrue(text(By.cssSelector(".single-widget h2")).equalsIgnoreCase("Subscription"));
        click(By.id("scrollUp"));
        waitAtTop();
        assertTrue(isShown(HERO, 10));
    }

    @Test
    @DisplayName("TC26 - Scroll Up without Arrow button")
    void tc26_scrollWithoutArrow() {
        open("/");
        js("window.scrollTo(0, document.body.scrollHeight);");
        assertTrue(text(By.cssSelector(".single-widget h2")).equalsIgnoreCase("Subscription"));
        js("window.scrollTo(0, 0);");
        waitAtTop();
        assertTrue(isShown(HERO, 10));
    }
}
