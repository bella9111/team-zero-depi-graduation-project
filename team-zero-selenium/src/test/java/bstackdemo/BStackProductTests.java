package bstackdemo;

import static org.junit.jupiter.api.Assertions.*;

import base.BStackBase;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class BStackProductTests extends BStackBase {

    private static final String IMAGES_LOADED = "return Array.from(document.querySelectorAll('.shelf-container .shelf-item img'))"
            + ".every(i => i.complete && i.naturalWidth > 0);";

    private static final By PRODUCTS_FOUND = By.cssSelector(".products-found h3");

    private void toggleVendor(String vendor) {
        click(By.xpath("//span[@class='checkmark'][normalize-space()='" + vendor + "']"));
    }

    private void sortBy(String option) {
        new Select(visible(By.cssSelector(".sort select"))).selectByVisibleText(option);
    }

    /**
     * Reads all product titles in a single JS call, so React re-renders
     * can never leave us holding stale WebElements halfway through.
     */
    @SuppressWarnings("unchecked")
    private List<String> safeTitles() {
        try {
            List<String> out = (List<String>) ((JavascriptExecutor) driver).executeScript(
                    "return Array.from(document.querySelectorAll('.shelf-container .shelf-item__title'))"
                            + ".map(e => e.textContent.trim());");
            return out == null ? List.of() : out;
        } catch (Exception e) {
            return List.of();
        }
    }

    private void waitForOnlyPrefix(String... prefixes) {
        wait.until(d -> {
            List<String> t = safeTitles();
            return !t.isEmpty() && t.stream().allMatch(x -> {
                for (String p : prefixes) {
                    if (x.startsWith(p)) {
                        return true;
                    }
                }
                return false;
            });
        });
    }

    /**
     * Reads the "N Product(s) found." counter without depending on Selenium's
     * visibility check. Returns -1 if the element is missing or has no number yet.
     */
    private int productsFoundCount() {
        List<WebElement> spans = driver.findElements(PRODUCTS_FOUND);
        if (spans.isEmpty()) {
            return -1;
        }
        try {
            String raw = (String) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].textContent;", spans.get(0));
            String digits = raw == null ? "" : raw.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? -1 : Integer.parseInt(digits);
        } catch (Exception e) {
            // element re-rendered (stale) or not readable yet
            return -1;
        }
    }

    private void waitForProducts() {
        wait.until(d -> !driver.findElements(PRODUCTS).isEmpty());
    }

    /**
     * Waits until the counter equals the number of product cards currently shown.
     */
    private void waitForCounterToMatch() {
        try {
            wait.until(d -> {
                int shown = driver.findElements(PRODUCTS).size();
                return shown > 0 && productsFoundCount() == shown;
            });
        } catch (org.openqa.selenium.TimeoutException e) {
            List<WebElement> holder = driver.findElements(By.cssSelector(".products-found"));
            String html = holder.isEmpty() ? "<NOT FOUND>" : holder.get(0).getAttribute("outerHTML");
            throw new AssertionError(
                    "Counter mismatch\n"
                            + "URL            : " + driver.getCurrentUrl() + "\n"
                            + "PRODUCTS count : " + driver.findElements(PRODUCTS).size() + "\n"
                            + "Counter value  : " + productsFoundCount() + "\n"
                            + ".products-found: " + html,
                    e);
        }
    }

    @Test
    @DisplayName("BS-TC10 - Products are listed and the counter matches")
    void bs10_productsListed() {
        openShop();
        waitForProducts();
        waitForCounterToMatch();
        int shown = driver.findElements(PRODUCTS).size();
        assertTrue(shown > 0);
        assertEquals(shown, productsFoundCount());
    }

    @Test
    @DisplayName("BS-TC11 - Every product card has title, price, image and Add to cart")
    void bs11_productCardComplete() {
        openShop();
        waitForProducts();
        for (WebElement product : driver.findElements(PRODUCTS)) {
            assertFalse(product.findElement(By.cssSelector(".shelf-item__title")).getText().isBlank());
            assertTrue(money(product.findElement(By.cssSelector(".shelf-item__price .val")).getText()) > 0);
            assertFalse(product.findElements(By.tagName("img")).isEmpty());
            assertFalse(product.findElements(By.cssSelector(".shelf-item__buy-btn")).isEmpty());
        }
    }

    @Test
    @DisplayName("BS-TC12 - Product titles are unique")
    void bs12_uniqueTitles() {
        openShop();
        waitForProducts();
        List<String> all = safeTitles();
        assertEquals(all.size(), new HashSet<>(all).size());
    }

    @ParameterizedTest(name = "BS-TC13 - Filter by vendor {0}")
    @CsvSource({ "Apple,iPhone", "Samsung,Galaxy", "Google,Pixel", "OnePlus,OnePlus" })
    void bs13_filterByVendor(String vendor, String prefix) {
        openShop();
        waitForProducts();
        toggleVendor(vendor);
        waitForOnlyPrefix(prefix);
        waitForCounterToMatch();
        assertEquals(driver.findElements(PRODUCTS).size(), productsFoundCount());
    }

    @Test
    @DisplayName("BS-TC14 - Filter by two vendors shows both")
    void bs14_filterTwoVendors() {
        openShop();
        waitForProducts();
        toggleVendor("Apple");
        toggleVendor("Samsung");
        waitForOnlyPrefix("iPhone", "Galaxy");
        List<String> t = safeTitles();
        assertTrue(t.stream().anyMatch(x -> x.startsWith("iPhone")));
        assertTrue(t.stream().anyMatch(x -> x.startsWith("Galaxy")));
    }

    @Test
    @DisplayName("BS-TC15 - Clearing a vendor filter restores all products")
    void bs15_clearFilter() {
        openShop();
        waitForProducts();
        int total = driver.findElements(PRODUCTS).size();
        toggleVendor("Apple");
        waitForOnlyPrefix("iPhone");
        toggleVendor("Apple");
        wait.until(d -> driver.findElements(PRODUCTS).size() == total);
        assertEquals(total, driver.findElements(PRODUCTS).size());
    }

    @Test
    @DisplayName("BS-TC16 - Sort by price lowest to highest")
    void bs16_sortAscending() {
        openShop();
        waitForProducts();
        sortBy("Lowest to highest");
        wait.until(d -> isSorted(productPrices(), true));
        assertTrue(isSorted(productPrices(), true));
    }

    @Test
    @DisplayName("BS-TC17 - Sort by price highest to lowest")
    void bs17_sortDescending() {
        openShop();
        waitForProducts();
        sortBy("Highest to lowest");
        wait.until(d -> isSorted(productPrices(), false));
        assertTrue(isSorted(productPrices(), false));
    }

    @Test
    @DisplayName("BS-TC18 - Filter and sort together")
    void bs18_filterAndSort() {
        openShop();
        waitForProducts();
        toggleVendor("Apple");
        waitForOnlyPrefix("iPhone");
        sortBy("Lowest to highest");
        wait.until(d -> isSorted(productPrices(), true));
        waitForOnlyPrefix("iPhone");
        assertTrue(isSorted(productPrices(), true));
    }

    @Test
    @DisplayName("BS-TC19 - Product images load for demouser")
    void bs19_imagesLoad() {
        signIn("demouser");
        wait.until(d -> (Boolean) js(IMAGES_LOADED));
        assertTrue((Boolean) js(IMAGES_LOADED));
    }

    @Test
    @DisplayName("BS-BUG01 - Product images should load for image_not_loading_user")
    void bug01_imagesDoNotLoad() {
        signIn("image_not_loading_user");
        assertTrue((Boolean) js(IMAGES_LOADED), "Product images are broken for image_not_loading_user");
    }
}