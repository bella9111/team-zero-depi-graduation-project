package base;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BaseTest {

    protected static final String BASE = "https://automationexercise.com";
    protected static final String PASSWORD = TestData.get("password");
    protected static final String FIRST = TestData.get("first.name");
    protected static final String LAST = TestData.get("last.name");
    protected static final String COMPANY = TestData.get("company");
    protected static final String ADDRESS = TestData.get("address1");
    protected static final String ADDRESS2 = TestData.get("address2");
    protected static final String COUNTRY = TestData.get("country");
    protected static final String STATE = TestData.get("state");
    protected static final String CITY = TestData.get("city");
    protected static final String ZIP = TestData.get("zip");
    protected static final String MOBILE = TestData.get("mobile");

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Path downloadDir;

    @BeforeEach
    void setUp() throws IOException {
        downloadDir = Files.createTempDirectory("tz-downloads");
        String driverPath = TestData.getOptional("chromedriver.path");
        if (driverPath != null) {
            System.setProperty("webdriver.chrome.driver", driverPath);
        }
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--disable-notifications", "--disable-popup-blocking");
        o.setPageLoadStrategy(PageLoadStrategy.EAGER);
        // Keep alerts open so tests can detect them with
        // alertAppears()/alertIsPresent()
        o.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        o.setExperimentalOption("prefs", Map.of(
                "download.default_directory", downloadDir.toString(),
                "download.prompt_for_download", false,
                "profile.default_content_setting_values.geolocation", 1));
        driver = new ChromeDriver(o);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void tearDown() {
        if (driver != null)
            driver.quit();
    }

    protected Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected boolean isShown(By by, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(by));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void waitUrl(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    protected String text(By by) {
        return visible(by).getText();
    }

    protected void type(By by, String value) {
        WebElement e = visible(by);
        e.clear();
        e.sendKeys(value);
    }

    protected void click(By by) {
        WebElement e = wait.until(ExpectedConditions.presenceOfElementLocated(by));
        js("arguments[0].scrollIntoView({block:'center'});", e);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .until(ExpectedConditions.elementToBeClickable(e)).click();
        } catch (WebDriverException ex) {
            js("arguments[0].click();", e);
        }
    }

    protected void jsClick(By by) {
        js("arguments[0].click();", wait.until(ExpectedConditions.presenceOfElementLocated(by)));
    }

    protected By qa(String name) {
        return By.cssSelector("[data-qa='" + name + "']");
    }

    protected void dismissConsent() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.fc-cta-consent")))
                    .click();
        } catch (Exception ignored) {

        }
    }

    protected void open(String path) {
        driver.get(BASE + path);
        dismissConsent();
    }

    protected void assertNoServerError() {
        String src = driver.getPageSource().toLowerCase();
        for (String marker : new String[] { "traceback", "internal server error", "sql syntax", "fatal error",
                "stack trace", "exception in thread", "whoops" }) {
            assertFalse(src.contains(marker), "Server error marker found on page: " + marker);
        }
    }

    protected boolean alertAppears(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(ExpectedConditions.alertIsPresent()).accept();
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected String uniqueEmail() {
        String[] parts = TestData.get("email").split("@");
        return parts[0] + "+" + System.currentTimeMillis() + "@" + parts[1];
    }

    protected String uniqueName() {
        return FIRST + " " + LAST;
    }

    protected int price(String s) {
        return Integer.parseInt(s.replaceAll("[^0-9]", ""));
    }

    protected void registerUser(String name, String email) {
        open("/login");
        signupFromLoginPage(name, email);
    }

    protected void signupFromLoginPage(String name, String email) {
        type(qa("signup-name"), name);
        type(qa("signup-email"), email);
        click(qa("signup-button"));
        fillAccountForm();
    }

    protected void submitAccountForm(String password, String zip, String mobile) {
        visible(By.id("password"));
        jsClick(By.id("id_gender2"));
        type(By.id("password"), password);
        new Select(driver.findElement(By.id("days"))).selectByValue("10");
        new Select(driver.findElement(By.id("months"))).selectByValue("5");
        new Select(driver.findElement(By.id("years"))).selectByValue("1995");
        jsClick(By.id("newsletter"));
        jsClick(By.id("optin"));
        type(By.id("first_name"), FIRST);
        type(By.id("last_name"), LAST);
        type(By.id("company"), COMPANY);
        type(By.id("address1"), ADDRESS);
        type(By.id("address2"), ADDRESS2);
        new Select(driver.findElement(By.id("country"))).selectByVisibleText(COUNTRY);
        type(By.id("state"), STATE);
        type(By.id("city"), CITY);
        type(By.id("zipcode"), zip);
        type(By.id("mobile_number"), mobile);
        click(qa("create-account"));
    }

    protected void fillAccountForm() {
        submitAccountForm(PASSWORD, ZIP, MOBILE);
        assertTrue(isShown(qa("account-created"), 15), "ACCOUNT CREATED! message was not displayed");
        click(qa("continue-button"));
    }

    protected void login(String email, String password) {
        open("/login");
        type(qa("login-email"), email);
        type(qa("login-password"), password);
        click(qa("login-button"));
    }

    protected void logout() {
        click(By.cssSelector("a[href='/logout']"));
    }

    protected By loggedInLabel() {
        return By.xpath("//a[contains(.,'Logged in as')]/b");
    }

    protected void deleteAccount() {
        visible(loggedInLabel());
        click(By.cssSelector("a[href='/delete_account']"));
        if (!isShown(qa("account-deleted"), 8)) {
            open("/delete_account");
        }
        assertTrue(isShown(qa("account-deleted"), 15), "ACCOUNT DELETED! message was not displayed");
        click(qa("continue-button"));
    }

    protected void addToCart(int productId) {
        jsClick(By.cssSelector("a.add-to-cart[data-product-id='" + productId + "']"));
        visible(By.cssSelector("#cartModal .modal-content"));
    }

    protected void continueShopping() {
        click(By.cssSelector("#cartModal button.close-modal"));
    }

    protected void viewCartFromModal() {
        click(By.cssSelector("#cartModal a[href='/view_cart']"));
    }

    protected int cartRows() {
        return driver.findElements(By.cssSelector("tr[id^='product-']")).size();
    }

    protected void fillPaymentAndConfirm() {
        click(By.cssSelector("a[href='/payment']"));
        type(qa("name-on-card"), "Team Zero");
        type(qa("card-number"), "4111111111111111");
        type(qa("cvc"), "123");
        type(qa("expiry-month"), "12");
        type(qa("expiry-year"), "2030");
        click(qa("pay-button"));
        assertTrue(isShown(qa("order-placed"), 15), "ORDER PLACED! message was not displayed");
    }

    protected void checkoutFromCart() {
        open("/view_cart");
        click(By.cssSelector(".check_out"));
    }

    protected static Path tempFile(String suffix, String content) {
        try {
            Path p = Files.createTempFile("tz", suffix);
            Files.writeString(p, content);
            return p;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}