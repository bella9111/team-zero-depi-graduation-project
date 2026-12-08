package automationexercise;

import static org.junit.jupiter.api.Assertions.*;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

public class AuthTests extends BaseTest {

    @Test
    @DisplayName("TC01 - Register User")
    void tc01_registerUser() {
        String name = uniqueName();
        registerUser(name, uniqueEmail());
        assertEquals(name, text(loggedInLabel()));
        deleteAccount();
    }

    @Test
    @DisplayName("TC02 - Login User with correct email and password")
    void tc02_loginCorrect() {
        String name = uniqueName(), email = uniqueEmail();
        registerUser(name, email);
        logout();
        login(email, PASSWORD);
        assertEquals(name, text(loggedInLabel()));
        deleteAccount();
    }

    @Test
    @DisplayName("TC03 - Login User with incorrect email and password")
    void tc03_loginIncorrect() {
        login("wrong" + System.currentTimeMillis() + "@mail.com", "badpass");
        assertTrue(text(By.xpath("//p[contains(text(),'incorrect')]"))
                .contains("Your email or password is incorrect!"));
    }

    @Test
    @DisplayName("TC04 - Logout User")
    void tc04_logout() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();
        waitUrl("/login");
        assertTrue(isShown(qa("login-button"), 10));
        login(email, PASSWORD);
        deleteAccount();
    }

    @Test
    @DisplayName("TC05 - Register User with existing email")
    void tc05_registerExistingEmail() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();
        open("/login");
        type(qa("signup-name"), "Another");
        type(qa("signup-email"), email);
        click(qa("signup-button"));
        assertTrue(text(By.xpath("//p[contains(text(),'already exist')]"))
                .contains("Email Address already exist!"));
        login(email, PASSWORD);
        deleteAccount();
    }

    @Test
    @DisplayName("NEG01 - Login with empty fields stays on login page")
    void neg01_loginEmpty() {
        open("/login");
        click(qa("login-button"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertFalse(isShown(loggedInLabel(), 2));
    }

    @Test
    @DisplayName("NEG02 - Signup with invalid email format is rejected")
    void neg02_signupInvalidEmail() {
        open("/login");
        type(qa("signup-name"), "Invalid Mail");
        type(qa("signup-email"), "not-an-email");
        click(qa("signup-button"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertFalse(isShown(By.id("password"), 2));
    }

    @Test
    @DisplayName("NEG03 - Login with valid email and wrong password fails")
    void neg03_wrongPassword() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();
        login(email, "WrongPass#1");
        assertTrue(isShown(By.xpath("//p[contains(text(),'incorrect')]"), 10));
        login(email, PASSWORD);
        deleteAccount();
    }

    @Test
    @DisplayName("NEG04 - Signup with empty name is rejected")
    void neg04_signupEmptyName() {
        open("/login");
        type(qa("signup-email"), uniqueEmail());
        click(qa("signup-button"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertFalse(isShown(By.id("password"), 2));
    }
}
