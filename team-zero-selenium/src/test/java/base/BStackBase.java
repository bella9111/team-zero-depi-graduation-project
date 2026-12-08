package base;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BStackBase extends BaseTest {

    protected static final String SHOP = "https://bstackdemo.com";
    protected static final String SHOP_PASSWORD = TestData.get("bstack.password");

    protected static final By PRODUCTS = By.cssSelector(".shelf-container .shelf-item");
    protected static final By BUY_BUTTONS = By.cssSelector(".shelf-container .shelf-item__buy-btn");
    protected static final By TITLES = By.cssSelector(".shelf-container .shelf-item__title");
    protected static final By CART_ITEMS = By.cssSelector(".float-cart__shelf-container .shelf-item");
    protected static final By BAG = By.cssSelector(".bag");
    protected static final By BAG_COUNT = By.cssSelector(".bag__quantity");
    protected static final By CART_OPEN = By.cssSelector(".float-cart--open");
    protected static final By CHECKOUT = By.cssSelector(".buy-btn");
    protected static final By SUBTOTAL = By.cssSelector(".sub-price__val");
    protected static final By USERNAME = By.cssSelector(".username");
    protected static final By API_ERROR = By.cssSelector(".api-error");
    protected static final By CONFIRMATION = By.id("confirmation-message");

    protected void openShop() {
        driver.get(SHOP);
        visible(PRODUCTS);
    }

    protected void openSignIn() {
        driver.get(SHOP + "/signin");
        visible(By.id("login-btn"));
    }

    protected void selectOption(String css, String value) {
        click(By.cssSelector(css));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(css + " input")))
                .sendKeys(value, Keys.ENTER);
    }

    protected void attemptSignIn(String user, String password) {
        openSignIn();
        if (user != null) {
            selectOption("#username", user);
        }
        if (password != null) {
            selectOption("#password", password);
        }
        click(By.id("login-btn"));
    }

    protected void signIn(String user) {
        attemptSignIn(user, SHOP_PASSWORD);
        visible(USERNAME);
        visible(PRODUCTS);
    }

    protected List<String> titles() {
        return driver.findElements(TITLES).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    protected List<Double> productPrices() {
        List<Double> prices = new ArrayList<>();
        for (WebElement product : driver.findElements(PRODUCTS)) {
            prices.add(money(product.findElement(By.cssSelector(".shelf-item__price .val")).getText()));
        }
        return prices;
    }

    protected double productPrice(int index) {
        return productPrices().get(index);
    }

    protected void addProduct(int index) {
        List<WebElement> buttons = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(BUY_BUTTONS, index));
        js("arguments[0].click();", buttons.get(index));
        wait.until(ExpectedConditions.presenceOfElementLocated(CART_OPEN));
    }

    protected int bagCount() {
        return Integer.parseInt(text(BAG_COUNT).trim());
    }

    protected void openCart() {
        if (driver.findElements(CART_OPEN).isEmpty()) {
            click(BAG);
        }
        wait.until(ExpectedConditions.presenceOfElementLocated(CART_OPEN));
    }

    protected void closeCart() {
        click(By.cssSelector(".float-cart__close-btn"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(CART_OPEN));
    }

    protected double money(String raw) {
        Matcher m = Pattern.compile("[0-9][0-9,]*(\\.[0-9]+)?").matcher(raw.replaceAll("\\s", ""));
        if (!m.find()) {
            throw new IllegalArgumentException("No amount found in: " + raw);
        }
        return Double.parseDouble(m.group().replace(",", ""));
    }

    protected boolean isSorted(List<Double> values, boolean ascending) {
        for (int i = 1; i < values.size(); i++) {
            int cmp = Double.compare(values.get(i - 1), values.get(i));
            if (ascending ? cmp > 0 : cmp < 0) {
                return false;
            }
        }
        return true;
    }

    protected void fillShipping(String first, String last, String address, String state, String postcode) {
        fillIfNotEmpty(By.id("firstNameInput"), first);
        fillIfNotEmpty(By.id("lastNameInput"), last);
        fillIfNotEmpty(By.id("addressLine1Input"), address);
        fillIfNotEmpty(By.id("provinceInput"), state);
        fillIfNotEmpty(By.id("postCodeInput"), postcode);
    }

    protected void fillValidShipping() {
        fillShipping(TestData.get("first.name"), TestData.get("last.name"), TestData.get("address1"),
                TestData.get("state"), TestData.get("zip"));
    }

    private void fillIfNotEmpty(By by, String value) {
        if (value != null && !value.isEmpty()) {
            type(by, value);
        }
    }

    protected void submitShipping() {
        click(By.id("checkout-shipping-continue"));
    }

    protected boolean anyDownload(int seconds) throws IOException, InterruptedException {
        for (int i = 0; i < seconds * 2; i++) {
            try (Stream<Path> s = Files.list(downloadDir)) {
                if (s.anyMatch(p -> !p.getFileName().toString().endsWith(".crdownload"))) {
                    return true;
                }
            }
            Thread.sleep(500);
        }
        return false;
    }
}
