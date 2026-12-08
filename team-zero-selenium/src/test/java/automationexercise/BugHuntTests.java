package automationexercise;

import static org.junit.jupiter.api.Assertions.*;

import base.BaseTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

public class BugHuntTests extends BaseTest {

    private static final String IMAGES_LOADED =
            "return Array.from(document.querySelectorAll('.features_items img'))"
                    + ".every(i => i.complete && i.naturalWidth > 0);";
    private static final String NO_HORIZONTAL_SCROLL =
            "return document.documentElement.scrollWidth <= window.innerWidth + 1;";
    private static final By REVIEW_SUCCESS = By.cssSelector("#review-section .alert-success");
    private static final By DUPLICATE_EMAIL_ERROR = By.xpath("//p[contains(text(),'already exist')]");

    private void addWithQuantity(String quantity) {
        open("/product_details/1");
        type(By.id("quantity"), quantity);
        click(By.cssSelector("button.cart"));
    }

    private List<String> cartQuantities() {
        open("/view_cart");
        wait.until(d -> !d.findElements(By.id("empty_cart")).isEmpty() || !d.findElements(By.id("cart_info_table")).isEmpty());
        return driver.findElements(By.cssSelector(".cart_quantity button")).stream()
                .map(WebElement::getText).map(String::trim).collect(Collectors.toList());
    }

    private void startSignup(String email) {
        open("/login");
        type(qa("signup-name"), uniqueName());
        type(qa("signup-email"), email);
        click(qa("signup-button"));
    }

    private void fillReview(String name, String email, String review) {
        open("/product_details/1");
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("review"), review);
        click(By.id("button-review"));
    }

    @Test
    @DisplayName("BH01 - Password fields are masked")
    void bh01_passwordMasked() {
        open("/login");
        assertEquals("password", visible(qa("login-password")).getAttribute("type"));
    }

    @Test
    @DisplayName("BH02 - Site is served over HTTPS")
    void bh02_https() {
        open("/");
        assertTrue(driver.getCurrentUrl().startsWith("https://"), "Site is not served over HTTPS");
    }

    @Test
    @DisplayName("BH03 - SQL injection string does not log in")
    void bh03_sqlInjectionLogin() {
        open("/login");
        type(qa("login-email"), "' OR '1'='1");
        type(qa("login-password"), "' OR '1'='1");
        click(qa("login-button"));
        assertFalse(isShown(loggedInLabel(), 3), "SQL injection string logged the user in");
        assertNoServerError();
    }

    @Test
    @DisplayName("BH04 - Script injection in review is not executed")
    void bh04_xssInReview() {
        fillReview("<script>alert(1)</script>", "bh@mail.com", "<img src=x onerror=alert(1)>");
        assertFalse(alertAppears(3), "Injected script was executed");
    }

    @ParameterizedTest(name = "BH05 - Quantity {0} is not accepted as a valid cart quantity")
    @ValueSource(strings = {"0", "-3", "2.5", "abc"})
    void bh05_invalidQuantity(String quantity) {
        addWithQuantity(quantity);
        for (String q : cartQuantities()) {
            assertTrue(q.matches("[1-9][0-9]*"), "Invalid quantity in cart: " + q);
        }
    }

    @Test
    @DisplayName("BH06 - Huge quantity does not break the cart")
    void bh06_hugeQuantity() {
        addWithQuantity("99999999999");
        cartQuantities();
        assertNoServerError();
    }

    @Test
    @DisplayName("BH07 - Special characters in search do not break the page")
    void bh07_searchSpecialCharacters() {
        open("/products");
        type(By.id("search_product"), "<>\"';--%");
        click(By.id("submit_search"));
        assertTrue(isShown(By.cssSelector("h2.title.text-center"), 10));
        assertNoServerError();
    }

    @Test
    @DisplayName("BH08 - Very long search text does not break the page")
    void bh08_longSearch() {
        open("/products");
        type(By.id("search_product"), "a".repeat(3000));
        click(By.id("submit_search"));
        assertTrue(isShown(By.cssSelector("h2.title.text-center"), 10));
        assertNoServerError();
    }

    @Test
    @DisplayName("BH09 - Checkout page is not reachable anonymously by URL")
    void bh09_anonymousCheckout() {
        open("/checkout");
        assertFalse(isShown(By.id("address_delivery"), 3), "Checkout address is visible to an anonymous visitor");
    }

    @Test
    @DisplayName("BH10 - Payment page is not reachable anonymously by URL")
    void bh10_anonymousPayment() {
        open("/payment");
        assertFalse(isShown(qa("pay-button"), 3), "Payment form is visible to an anonymous visitor");
    }

    @Test
    @DisplayName("BH11 - Invoice cannot be downloaded anonymously")
    void bh11_anonymousInvoice() throws Exception {
        open("/download_invoice/1");
        Thread.sleep(3000);
        try (Stream<Path> files = Files.list(downloadDir)) {
            assertEquals(0, files.count(), "An invoice was downloaded without being logged in");
        }
    }

    @Test
    @DisplayName("BH12 - Back button after logout does not show the account")
    void bh12_backAfterLogout() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();
        driver.navigate().back();
        assertFalse(isShown(loggedInLabel(), 3), "Logged in state shown after logout and Back");
        login(email, PASSWORD);
        deleteAccount();
    }

    @Test
    @DisplayName("BH13 - Deleted account can no longer log in")
    void bh13_deletedAccountLogin() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        deleteAccount();
        login(email, PASSWORD);
        assertTrue(isShown(By.xpath("//p[contains(text(),'incorrect')]"), 10), "Deleted account can still log in");
    }

    @Test
    @DisplayName("BH14 - Letters in the mobile number are rejected")
    void bh14_mobileLetters() {
        startSignup(uniqueEmail());
        submitAccountForm(PASSWORD, ZIP, "abcdefgh");
        assertFalse(isShown(qa("account-created"), 5), "Account was created with letters in the mobile number");
    }

    @Test
    @DisplayName("BH15 - One character password is rejected")
    void bh15_weakPassword() {
        startSignup(uniqueEmail());
        submitAccountForm("1", ZIP, MOBILE);
        assertFalse(isShown(qa("account-created"), 5), "Account was created with a one character password");
    }

    @Test
    @DisplayName("BH16 - Same email in different letter case is treated as existing")
    void bh16_emailCase() {
        String email = uniqueEmail();
        registerUser(uniqueName(), email);
        logout();
        startSignup(email.toUpperCase());
        boolean rejected = isShown(DUPLICATE_EMAIL_ERROR, 10);
        login(email, PASSWORD);
        deleteAccount();
        assertTrue(rejected, "Existing email was accepted again with different letter case");
    }

    @Test
    @DisplayName("BH17 - All product images load on the products page")
    void bh17_productImages() {
        open("/products");
        js("window.scrollTo(0, document.body.scrollHeight);");
        boolean loaded;
        try {
            wait.until(d -> (Boolean) js(IMAGES_LOADED));
            loaded = true;
        } catch (TimeoutException e) {
            loaded = false;
        }
        assertTrue(loaded, "Some product images failed to load");
    }

    @ParameterizedTest(name = "BH18 - No horizontal scroll on mobile width at {0}")
    @ValueSource(strings = {"/", "/products", "/login", "/view_cart", "/contact_us"})
    void bh18_mobileLayout(String path) {
        driver.manage().window().setSize(new Dimension(375, 812));
        open(path);
        visible(By.tagName("body"));
        assertTrue((Boolean) js(NO_HORIZONTAL_SCROLL), "Horizontal scroll at mobile width on " + path);
    }

    @ParameterizedTest(name = "BH19 - Page title is not empty at {0}")
    @ValueSource(strings = {"/", "/products", "/login", "/view_cart", "/contact_us", "/test_cases"})
    void bh19_pageTitle(String path) {
        open(path);
        assertFalse(driver.getTitle().isBlank(), "Empty page title on " + path);
    }

    @Test
    @DisplayName("BH20 - Cart keeps items after page refresh")
    void bh20_cartAfterRefresh() {
        open("/products");
        addToCart(1);
        continueShopping();
        driver.navigate().refresh();
        open("/view_cart");
        assertTrue(isShown(By.cssSelector("tr[id^='product-']"), 8), "Cart was emptied by a page refresh");
    }

    @Test
    @DisplayName("BH21 - Contact form rejects an invalid email")
    void bh21_contactInvalidEmail() {
        open("/contact_us");
        type(qa("name"), "Basant Hany");
        type(qa("email"), "not-an-email");
        type(qa("subject"), "Subject");
        type(qa("message"), "Message");
        click(qa("submit-button"));
        assertFalse(alertAppears(3), "Contact form accepted an invalid email");
    }

    @Test
    @DisplayName("BH22 - Review is rejected with an invalid email")
    void bh22_reviewInvalidEmail() {
        fillReview("Basant Hany", "not-an-email", "Nice product");
        assertFalse(isShown(REVIEW_SUCCESS, 3), "Review accepted with an invalid email");
    }

    @Test
    @DisplayName("BH23 - Empty review form is rejected")
    void bh23_reviewEmpty() {
        open("/product_details/1");
        click(By.id("button-review"));
        assertFalse(isShown(REVIEW_SUCCESS, 3), "Empty review was accepted");
    }
}
