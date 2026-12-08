package bstackdemo;

import static org.junit.jupiter.api.Assertions.*;

import base.BStackBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;

public class BStackAuthTests extends BStackBase {

    private static final By LOGOUT = By.xpath(
            "//*[@id='logout' or normalize-space(text())='Logout']");
    private static final By SIGNIN = By.xpath(
            "//*[@id='signin' or normalize-space(text())='Sign In']");

    @Test
    @DisplayName("BS-TC01 - Sign in with demouser")
    void bs01_signInDemouser() {
        signIn("demouser");
        assertEquals("demouser", text(USERNAME));
        assertTrue(isShown(LOGOUT, 10), "Logout button not shown after sign in");
    }

    @ParameterizedTest(name = "BS-TC02 - Sign in with {0}")
    @ValueSource(strings = { "demouser", "image_not_loading_user", "existing_orders_user", "fav_user" })
    void bs02_signInAllValidUsers(String user) {
        signIn(user);
        assertEquals(user, text(USERNAME));
    }

    @Test
    @DisplayName("BS-TC03 - Locked user cannot sign in")
    void bs03_lockedUser() {
        attemptSignIn("locked_user", SHOP_PASSWORD);
        assertTrue(text(API_ERROR).contains("Your account has been locked."));
        assertFalse(isShown(USERNAME, 2));
    }

    @Test
    @DisplayName("BS-TC04 - Sign in without username shows error")
    void bs04_noUsername() {
        attemptSignIn(null, SHOP_PASSWORD);
        assertTrue(text(API_ERROR).contains("Invalid Username"));
    }

    @Test
    @DisplayName("BS-TC05 - Sign in without password shows error")
    void bs05_noPassword() {
        attemptSignIn("demouser", null);
        assertTrue(text(API_ERROR).contains("Invalid Password"));
    }

    @Test
    @DisplayName("BS-TC06 - Sign in with empty form shows error")
    void bs06_emptyForm() {
        attemptSignIn(null, null);
        assertTrue(text(API_ERROR).contains("Invalid Username"));
        assertFalse(isShown(USERNAME, 2));
    }

    @Test
    @DisplayName("BS-TC07 - Logout returns to anonymous state")
    void bs07_logout() {
        signIn("demouser");
        assertEquals("demouser", text(USERNAME));
        assertTrue(isShown(LOGOUT, 10), "Logout button not shown after sign in");
        click(LOGOUT);
        assertTrue(isShown(SIGNIN, 10), "Sign In link not shown after logout");
        assertFalse(isShown(USERNAME, 2), "Username still shown after logout");
    }

    @Test
    @DisplayName("BS-TC08 - Sign In link opens the login form")
    void bs08_signInLink() {
        openShop();
        click(SIGNIN);
        waitUrl("/signin");
        assertTrue(isShown(By.id("login-btn"), 10), "Login button not shown on sign in page");
    }
}