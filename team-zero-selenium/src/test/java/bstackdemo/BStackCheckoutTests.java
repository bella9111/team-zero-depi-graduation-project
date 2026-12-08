package bstackdemo;

import static org.junit.jupiter.api.Assertions.*;

import base.BStackBase;
import base.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;

public class BStackCheckoutTests extends BStackBase {

    private String startCheckout() {
        signIn("demouser");
        String title = titles().get(0);
        addProduct(0);
        click(CHECKOUT);
        waitUrl("/checkout");
        return title;
    }

    private void assertOrderConfirmed() {
        assertTrue(text(CONFIRMATION).contains("Your Order has been successfully placed."));
    }

    @Test
    @DisplayName("BS-TC50 - Place an order with valid shipping details")
    void bs50_placeOrder() {
        startCheckout();
        fillValidShipping();
        submitShipping();
        assertOrderConfirmed();
    }

    @Test
    @DisplayName("BS-TC51 - Checkout page shows the product being ordered")
    void bs51_checkoutShowsProduct() {
        String title = startCheckout();
        assertTrue(visible(By.tagName("body")).getText().contains(title));
    }

    @ParameterizedTest(name = "BS-TC52 - Order is rejected when {0} is empty")
    @ValueSource(strings = { "first name", "last name", "address", "state", "postal code" })
    void bs52_missingField(String missing) {
        startCheckout();
        String first = TestData.get("first.name");
        String last = TestData.get("last.name");
        String address = TestData.get("address1");
        String state = TestData.get("state");
        String zip = TestData.get("zip");
        fillShipping(
                missing.equals("first name") ? "" : first,
                missing.equals("last name") ? "" : last,
                missing.equals("address") ? "" : address,
                missing.equals("state") ? "" : state,
                missing.equals("postal code") ? "" : zip);
        submitShipping();
        assertFalse(isShown(CONFIRMATION, 3), "Order was accepted with an empty " + missing);
        assertTrue(driver.getCurrentUrl().contains("/checkout"));
    }

    @Test
    @DisplayName("BS-TC53 - Order is rejected when all shipping fields are empty")
    void bs53_allEmpty() {
        startCheckout();
        submitShipping();
        assertFalse(isShown(CONFIRMATION, 3), "Order was accepted with an empty form");
        assertTrue(driver.getCurrentUrl().contains("/checkout"));
    }

    @Test
    @DisplayName("BS-TC54 - Download the order receipt")
    void bs54_downloadReceipt() throws Exception {
        startCheckout();
        fillValidShipping();
        submitShipping();
        assertOrderConfirmed();
        click(By.id("downloadpdf"));
        assertTrue(anyDownload(20), "Order receipt was not downloaded");
    }

    @Test
    @DisplayName("BS-TC55 - Continue Shopping returns to an empty cart")
    void bs55_continueShopping() {
        startCheckout();
        fillValidShipping();
        submitShipping();
        assertOrderConfirmed();
        click(By.xpath("//button[contains(normalize-space(),'Continue Shopping')]"));
        visible(PRODUCTS);
        assertEquals(0, bagCount());
    }

    @Test
    @DisplayName("BS-TC56 - Place an order with three products")
    void bs56_orderThreeProducts() {
        signIn("demouser");
        addProduct(0);
        addProduct(1);
        addProduct(2);
        wait.until(d -> bagCount() == 3);
        click(CHECKOUT);
        waitUrl("/checkout");
        fillValidShipping();
        submitShipping();
        assertOrderConfirmed();
    }

    @Test
    @DisplayName("BS-TC57 - Place an order as existing_orders_user")
    void bs57_orderAsExistingOrdersUser() {
        signIn("existing_orders_user");
        addProduct(0);
        click(CHECKOUT);
        waitUrl("/checkout");
        fillValidShipping();
        submitShipping();
        assertOrderConfirmed();
    }

}
