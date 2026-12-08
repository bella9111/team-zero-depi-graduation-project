package bstackdemo;

import static org.junit.jupiter.api.Assertions.*;

import base.BStackBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;

public class BStackAccountPagesTests extends BStackBase {

    @Test
    @DisplayName("BS-TC60 - Orders page lists orders for existing_orders_user")
    void bs60_ordersList() {
        signIn("existing_orders_user");
        click(By.id("orders"));
        waitUrl("/orders");
        visible(By.cssSelector(".order"));
        assertFalse(driver.findElements(By.cssSelector(".order")).isEmpty());
    }

    @Test
    @DisplayName("BS-TC61 - Orders page opens for demouser")
    void bs61_ordersPageDemouser() {
        signIn("demouser");
        click(By.id("orders"));
        waitUrl("/orders");
        assertTrue(driver.getCurrentUrl().contains("/orders"));
    }

    @Test
    @DisplayName("BS-TC62 - Favourites page lists products for fav_user")
    void bs62_favouritesFavUser() {
        signIn("fav_user");
        click(By.id("favourites"));
        waitUrl("/favourites");
        visible(By.cssSelector(".shelf-item"));
        assertFalse(driver.findElements(By.cssSelector(".shelf-item")).isEmpty());
    }

    @Test
    @DisplayName("BS-TC63 - Add a product to favourites")
    void bs63_addFavourite() {
        signIn("demouser");
        String title = titles().get(0);
        By heart = By.cssSelector(
                ".shelf-container .shelf-item [class*='heart'], .shelf-container .shelf-item button:not(.shelf-item__buy-btn)");
        click(heart);
        click(By.id("favourites"));
        waitUrl("/favourites");
        visible(By.cssSelector(".shelf-item"));
        assertTrue(visible(By.tagName("body")).getText().contains(title));
    }

    @Test
    @DisplayName("BS-TC64 - Offers page opens for a signed in user")
    void bs64_offers() {
        signIn("demouser");
        click(By.id("offers"));
        waitUrl("/offers");
        assertTrue(driver.getCurrentUrl().contains("/offers"));
    }

    @ParameterizedTest(name = "BS-TC65 - {0} requires sign in")
    @CsvSource({"orders,/signin", "favourites,/signin", "offers,/signin"})
    void bs65_protectedPages(String link, String expectedPart) {
        openShop();
        click(By.id(link));
        waitUrl(expectedPart);
        assertTrue(isShown(By.id("login-btn"), 10));
    }
}
