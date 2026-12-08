package automationexercise;

import static org.junit.jupiter.api.Assertions.*;

import base.BaseTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CartAndCheckoutTests extends BaseTest {

    private static final By CART_ROW = By.cssSelector("tr[id^='product-']");

    private int rows() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.presenceOfElementLocated(CART_ROW));
        } catch (TimeoutException ignored) {
        }
        return driver.findElements(CART_ROW).size();
    }

    private void waitFor(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }

    private void goToCheckout() {
        checkoutFromCart();
        waitFor("/checkout");
        assertTrue(isShown(By.id("address_delivery"), 10));
    }

    private void placeOrder(String note) {
        type(By.name("message"), note);
        fillPaymentAndConfirm();
        click(qa("continue-button"));
    }

    @Test
    @DisplayName("TC12 - Add Products in Cart")
    void tc12_addProducts() {
        open("/products");
        addToCart(1);
        continueShopping();
        addToCart(2);
        viewCartFromModal();
        waitFor("/view_cart");
        assertEquals(2, rows());
        for (int id : new int[] {1, 2}) {
            int unit = price(text(By.cssSelector("#product-" + id + " .cart_price p")));
            int total = price(text(By.cssSelector("#product-" + id + " .cart_total_price")));
            assertEquals("1", text(By.cssSelector("#product-" + id + " .cart_quantity button")));
            assertEquals(unit, total);
        }
    }

    @Test
    @DisplayName("TC13 - Verify Product quantity in Cart")
    void tc13_quantityInCart() {
        open("/product_details/1");
        type(By.id("quantity"), "4");
        click(By.cssSelector("button.cart"));
        viewCartFromModal();
        waitFor("/view_cart");
        assertEquals("4", text(By.cssSelector("#product-1 .cart_quantity button")));
        int unit = price(text(By.cssSelector("#product-1 .cart_price p")));
        assertEquals(unit * 4, price(text(By.cssSelector("#product-1 .cart_total_price"))));
    }

    @Test
    @DisplayName("TC17 - Remove Products From Cart")
    void tc17_removeFromCart() {
        open("/products");
        addToCart(1);
        viewCartFromModal();
        waitFor("/view_cart");
        assertEquals(1, rows());
        click(By.cssSelector(".cart_quantity_delete"));
        assertTrue(isShown(By.id("empty_cart"), 10));
    }

    @Test
    @DisplayName("TC14 - Place Order: Register while Checkout")
    void tc14_registerWhileCheckout() {
        open("/products");
        addToCart(1);
        viewCartFromModal();
        waitFor("/view_cart");
        click(By.cssSelector(".check_out"));
        click(By.cssSelector("#checkoutModal a[href='/login']"));
        waitFor("/login");
        String name = uniqueName();
        signupFromLoginPage(name, uniqueEmail());
        assertEquals(name, text(loggedInLabel()));
        goToCheckout();
        assertTrue(isShown(By.id("cart_info"), 10));
        placeOrder("Please deliver fast");
        deleteAccount();
    }

    @Test
    @DisplayName("TC15 - Place Order: Register before Checkout")
    void tc15_registerBeforeCheckout() {
        registerUser(uniqueName(), uniqueEmail());
        open("/products");
        addToCart(1);
        continueShopping();
        goToCheckout();
        placeOrder("Please deliver fast");
        deleteAccount();
    }

    @Test
    @DisplayName("TC16 - Place Order: Login before Checkout")
    void tc16_loginBeforeCheckout() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();
        login(email, PASSWORD);
        assertTrue(isShown(loggedInLabel(), 10));
        open("/products");
        addToCart(1);
        continueShopping();
        goToCheckout();
        placeOrder("Please deliver fast");
        deleteAccount();
    }

    @Test
    @DisplayName("TC20 - Search Products and Verify Cart After Login")
    void tc20_cartAfterLogin() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();

        open("/products");
        type(By.id("search_product"), "Top");
        click(By.id("submit_search"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).equalsIgnoreCase("Searched Products"));
        jsClick(By.cssSelector(".features_items a.add-to-cart"));
        visible(By.cssSelector("#cartModal .modal-content"));
        viewCartFromModal();
        waitFor("/view_cart");
        int before = rows();
        assertTrue(before >= 1);

        login(email, PASSWORD);
        assertTrue(isShown(loggedInLabel(), 10));
        open("/view_cart");
        assertEquals(before, rows(), "Cart items disappeared after login");
        deleteAccount();
    }

    @Test
    @DisplayName("TC23 - Verify address details in checkout page")
    void tc23_verifyAddress() {
        registerUser(uniqueName(), uniqueEmail());
        open("/products");
        addToCart(1);
        continueShopping();
        goToCheckout();
        for (String id : new String[] {"address_delivery", "address_invoice"}) {
            String t = text(By.id(id));
            for (String part : new String[] {FIRST, LAST, COMPANY, ADDRESS, ADDRESS2, CITY, STATE, ZIP, COUNTRY, MOBILE}) {
                assertTrue(t.contains(part), id + " is missing: " + part);
            }
        }
        deleteAccount();
    }

    @Test
    @DisplayName("TC24 - Download Invoice after purchase order")
    void tc24_downloadInvoice() throws Exception {
        registerUser(uniqueName(), uniqueEmail());
        open("/products");
        addToCart(1);
        continueShopping();
        goToCheckout();
        type(By.name("message"), "Invoice test");
        fillPaymentAndConfirm();
        click(By.cssSelector("a[href^='/download_invoice']"));
        assertTrue(waitForDownload(20), "Invoice file was not downloaded");
        click(qa("continue-button"));
        deleteAccount();
    }

    @Test
    @DisplayName("NEG10 - Empty cart shows empty message")
    void neg10_emptyCart() {
        open("/view_cart");
        assertTrue(isShown(By.id("empty_cart"), 10));
    }

    @Test
    @DisplayName("NEG11 - Cart total equals unit price x quantity")
    void neg11_cartTotal() {
        open("/products");
        addToCart(1);
        continueShopping();
        addToCart(2);
        viewCartFromModal();
        waitFor("/view_cart");
        assertEquals(2, rows());
        int expected = 0;
        int actual = 0;
        for (int id : new int[] {1, 2}) {
            int unit = price(text(By.cssSelector("#product-" + id + " .cart_price p")));
            int qty = Integer.parseInt(text(By.cssSelector("#product-" + id + " .cart_quantity button")).trim());
            expected += unit * qty;
            actual += price(text(By.cssSelector("#product-" + id + " .cart_total_price")));
        }
        assertEquals(expected, actual);
    }

    private boolean waitForDownload(int seconds) throws IOException, InterruptedException {
        for (int i = 0; i < seconds * 2; i++) {
            try (Stream<Path> s = Files.list(downloadDir)) {
                if (s.anyMatch(p -> p.getFileName().toString().startsWith("invoice")
                        && !p.getFileName().toString().endsWith(".crdownload"))) {
                    return true;
                }
            }
            Thread.sleep(500);
        }
        return false;
    }
}
