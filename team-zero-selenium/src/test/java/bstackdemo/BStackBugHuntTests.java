package bstackdemo;

import static org.junit.jupiter.api.Assertions.*;

import base.BStackBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;

public class BStackBugHuntTests extends BStackBase {

    // Match by id OR by visible text, so the tests survive if the id differs.
    private static final By LOGOUT = By.xpath(
            "//*[@id='logout' or normalize-space(text())='Logout']");

    private static final String IMAGES_LOADED = "return Array.from(document.querySelectorAll('.shelf-container .shelf-item img'))"
            + ".every(i => i.complete && i.naturalWidth > 0);";
    private static final String NO_HORIZONTAL_SCROLL = "return document.documentElement.scrollWidth <= window.innerWidth + 1;";

    private By quantityButton(String sign) {
        return By.xpath("//button[contains(@class,'change-product-button')][normalize-space()='" + sign + "']");
    }

    private void startCheckout() {
        signIn("demouser");
        addProduct(0);
        click(CHECKOUT);
        waitUrl("/checkout");
    }

    @Test
    @DisplayName("BSH01 - No horizontal scroll on mobile width")
    void bsh01_mobileLayout() {
        ((org.openqa.selenium.chrome.ChromeDriver) driver).executeCdpCommand(
                "Emulation.setDeviceMetricsOverride",
                java.util.Map.of("width", 375, "height", 812,
                        "deviceScaleFactor", 2, "mobile", true));
        openShop();

        Object scrollW = js("return document.documentElement.scrollWidth");
        Object innerW = js("return window.innerWidth");
        assertTrue((Boolean) js(NO_HORIZONTAL_SCROLL),
                "Horizontal scroll at mobile width: scrollWidth=" + scrollW + " innerWidth=" + innerW);
    }

    @Test
    @DisplayName("BSH02 - Session survives a page refresh")
    void bsh02_sessionAfterRefresh() {
        signIn("demouser");
        driver.navigate().refresh();
        assertTrue(isShown(USERNAME, 10), "User was signed out by a page refresh");
    }

    @Test
    @DisplayName("BSH03 - Back button after logout does not show the account")
    void bsh03_backAfterLogout() {
        signIn("demouser");
        assertEquals("demouser", text(USERNAME));
        click(LOGOUT);
        driver.navigate().back();
        assertFalse(isShown(USERNAME, 3), "Signed in state shown after logout and Back");
    }

    @Test
    @DisplayName("BSH04 - Checkout page is not reachable anonymously by URL")
    void bsh04_anonymousCheckout() {
        driver.get(SHOP + "/checkout");
        assertFalse(isShown(By.id("checkout-shipping-continue"), 3),
                "Shipping form is visible to an anonymous visitor");
    }

    @Test
    @DisplayName("BSH05 - Confirmation page is not reachable anonymously by URL")
    void bsh05_anonymousConfirmation() {
        driver.get(SHOP + "/confirmation");
        assertFalse(isShown(CONFIRMATION, 3), "Order confirmation is visible without placing an order");
    }

    @Test
    @DisplayName("BSH06 - Minus button never produces zero or negative quantity")
    void bsh06_minusAtOne() throws Exception {
        openShop();
        addProduct(0);
        click(quantityButton("-"));
        Thread.sleep(1500);
        String cart = driver.findElement(By.cssSelector(".float-cart")).getText();
        assertFalse(cart.contains("Quantity: 0") || cart.contains("Quantity: -"), "Invalid quantity shown: " + cart);
        assertTrue(bagCount() >= 0);
    }

    @Test
    @DisplayName("BSH07 - Quantity can be increased many times and subtotal stays correct")
    void bsh07_manyIncrements() {
        openShop();
        double unit = productPrice(0);
        addProduct(0);
        for (int expected = 2; expected <= 10; expected++) {
            click(quantityButton("+"));
            int target = expected;
            wait.until(d -> bagCount() == target);
        }
        wait.until(d -> Math.abs(money(text(SUBTOTAL)) - unit * 10) < 0.01);
        assertEquals(unit * 10, money(text(SUBTOTAL)), 0.01);
    }

    @Test
    @DisplayName("BSH08 - Numeric first name is rejected")
    void bsh08_numericFirstName() {
        startCheckout();
        fillShipping("12345", "Hany", "12 El Tahrir Street", "Cairo", "11511");
        submitShipping();
        assertFalse(isShown(CONFIRMATION, 4), "Order accepted with a numeric first name");
    }

    @Test
    @DisplayName("BSH09 - Script injection in address is not executed")
    void bsh09_scriptInAddress() {
        startCheckout();
        fillShipping("Basant", "Hany", "<script>alert(1)</script>", "Cairo", "11511");
        submitShipping();
        assertFalse(alertAppears(3), "Injected script was executed");
    }

    @Test
    @DisplayName("BSH10 - Very long first name does not break the checkout page")
    void bsh10_longFirstName() {
        startCheckout();
        fillShipping("A".repeat(500), "Hany", "12 El Tahrir Street", "Cairo", "11511");
        submitShipping();
        assertTrue(isShown(CONFIRMATION, 5) || isShown(By.id("checkout-shipping-continue"), 1),
                "Page broke after submitting a very long first name");
    }

    @ParameterizedTest(name = "BSH11 - Product images load for {0}")
    @ValueSource(strings = { "fav_user", "existing_orders_user" })
    void bsh11_imagesForOtherUsers(String user) {
        signIn(user);
        wait.until(d -> (Boolean) js(IMAGES_LOADED));
        assertTrue((Boolean) js(IMAGES_LOADED));
    }

    @Test
    @DisplayName("BSH12 - Offers page does not break")
    void bsh12_offersPage() {
        signIn("demouser");
        click(By.id("offers"));
        waitUrl("/offers");
        assertNoServerError();
    }

    @Test
    @DisplayName("BSH13 - Favourite toggled twice is removed")
    void bsh13_favouriteToggle() {
        signIn("demouser");
        String title = titles().get(0);
        By heart = By.cssSelector(
                ".shelf-container .shelf-item [class*='heart'], .shelf-container .shelf-item button:not(.shelf-item__buy-btn)");
        click(heart);
        click(heart);
        click(By.id("favourites"));
        waitUrl("/favourites");
        assertFalse(visible(By.tagName("body")).getText().contains(title),
                "Product still in favourites after toggling twice");
    }

    @Test
    @DisplayName("BSH14 - Page title is not empty")
    void bsh14_title() {
        openShop();
        assertFalse(driver.getTitle().isBlank(), "Empty page title");
    }
}