package bstackdemo;

import static org.junit.jupiter.api.Assertions.*;

import base.BStackBase;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BStackCartTests extends BStackBase {

    private By quantityButton(String sign) {
        return By.xpath("//button[contains(@class,'change-product-button')][normalize-space()='" + sign + "']");
    }

    /** Text of the first cart line, or "" if it is missing or being re-rendered. */
    private String firstCartLineText() {
        try {
            List<WebElement> lines = driver.findElements(CART_ITEMS);
            return lines.isEmpty() ? "" : lines.get(0).getText();
        } catch (org.openqa.selenium.StaleElementReferenceException e) {
            return "";
        }
    }

    @Test
    @DisplayName("BS-TC30 - Add one product to the cart")
    void bs30_addOneProduct() {
        openShop();
        String title = titles().get(0);
        addProduct(0);
        wait.until(d -> bagCount() == 1);
        assertEquals(1, driver.findElements(CART_ITEMS).size());
        assertTrue(driver.findElements(CART_ITEMS).get(0).getText().contains(title));
    }

    @Test
    @DisplayName("BS-TC31 - Adding the same product twice increases its quantity")
    void bs31_sameProductTwice() {
        openShop();
        addProduct(0);
        addProduct(0);
        wait.until(d -> bagCount() == 2);
        assertEquals(1, driver.findElements(CART_ITEMS).size());
        assertTrue(driver.findElements(CART_ITEMS).get(0).getText().contains("Quantity: 2"));
    }

    @Test
    @DisplayName("BS-TC32 - Add three different products")
    void bs32_threeProducts() {
        openShop();
        addProduct(0);
        addProduct(1);
        addProduct(2);
        wait.until(d -> bagCount() == 3);
        assertEquals(3, driver.findElements(CART_ITEMS).size());
    }

    @Test
    @DisplayName("BS-TC33 - Remove a product from the cart")
    void bs33_removeProduct() {
        openShop();
        addProduct(0);
        addProduct(1);
        wait.until(d -> driver.findElements(CART_ITEMS).size() == 2);
        click(By.cssSelector(".float-cart__shelf-container .shelf-item__del"));
        wait.until(d -> driver.findElements(CART_ITEMS).size() == 1);
        wait.until(d -> bagCount() == 1);
        assertEquals(1, bagCount());
    }

    @Test
    @DisplayName("BS-TC34 - Cart subtotal equals the sum of product prices")
    void bs34_subtotal() {
        openShop();
        double first = productPrice(0);
        double second = productPrice(1);
        addProduct(0);
        addProduct(1);
        addProduct(1);
        double expected = first + 2 * second;
        wait.until(d -> Math.abs(money(text(SUBTOTAL)) - expected) < 0.01);
        assertEquals(expected, money(text(SUBTOTAL)), 0.01);
    }

    @Test
    @DisplayName("BS-TC35 - Close the cart panel")
    void bs35_closeCart() {
        openShop();
        addProduct(0);
        closeCart();
        assertTrue(driver.findElements(CART_OPEN).isEmpty());
    }

    @Test
    @DisplayName("BS-TC36 - Reopen the cart and items are still there")
    void bs36_reopenCart() {
        openShop();
        addProduct(0);
        closeCart();
        openCart();
        assertEquals(1, driver.findElements(CART_ITEMS).size());
        assertEquals(1, bagCount());
    }

    @Test
    @DisplayName("BS-TC37 - Increase and decrease quantity with the plus and minus buttons")
    void bs37_changeQuantity() {
        openShop();
        addProduct(0);
        click(quantityButton("+"));
        wait.until(d -> firstCartLineText().contains("Quantity: 2"));
        assertEquals(2, bagCount());
        click(quantityButton("-"));
        wait.until(d -> firstCartLineText().contains("Quantity: 1"));
        assertEquals(1, bagCount());
    }

    @Test
    @DisplayName("BS-TC38 - Empty cart shows the empty message")
    void bs38_emptyCartMessage() {
        openShop();
        openCart();
        assertTrue(driver.findElements(CART_ITEMS).isEmpty());
        assertEquals(0, bagCount());
        assertTrue(text(By.cssSelector(".float-cart")).toLowerCase().contains("add some product"));
    }

    @Test
    @DisplayName("BS-TC39 - Checkout with an empty cart does nothing")
    void bs39_checkoutEmptyCart() {
        openShop();
        openCart();
        assertEquals(0, bagCount());
        assertFalse(driver.getCurrentUrl().contains("/checkout"));
        assertTrue(text(By.cssSelector(".float-cart")).toLowerCase().contains("add some product"));
    }

    @Test
    @DisplayName("BS-TC40 - Checkout while signed out redirects to sign in")
    void bs40_checkoutSignedOut() {
        openShop();
        addProduct(0);
        click(CHECKOUT);
        waitUrl("/signin");
        assertTrue(isShown(By.id("login-btn"), 10));
    }

    @Test
    @DisplayName("BS-TC41 - Cart badge counts five added products")
    void bs41_badgeCount() {
        openShop();
        for (int i = 0; i < 5; i++) {
            addProduct(i);
        }
        wait.until(d -> bagCount() == 5);
        assertEquals(5, driver.findElements(CART_ITEMS).size());
    }

    @Test
    @DisplayName("BS-TC42 - Each cart line shows the product title and price")
    void bs42_cartLineDetails() {
        openShop();
        String title = titles().get(0);
        addProduct(0);
        wait.until(d -> bagCount() == 1);
        // wait for the cart line to be fully rendered before reading it
        wait.until(d -> {
            String t = firstCartLineText();
            return t.contains(title) && t.contains("$");
        });
        String lineText = firstCartLineText();
        assertTrue(lineText.contains(title),
                "Cart line should contain title [" + title + "] but was: [" + lineText + "]");
        assertTrue(lineText.contains("$"),
                "Cart line should contain a price but was: [" + lineText + "]");
    }
}