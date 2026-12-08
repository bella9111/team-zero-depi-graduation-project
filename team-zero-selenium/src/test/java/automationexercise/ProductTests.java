package automationexercise;

import static org.junit.jupiter.api.Assertions.*;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

public class ProductTests extends BaseTest {

    private static final By PRODUCT_CARDS = By.cssSelector(".features_items .product-image-wrapper");

    @Test
    @DisplayName("TC08 - Verify All Products and product detail page")
    void tc08_allProductsAndDetail() {
        open("/products");
        assertTrue(text(By.cssSelector("h2.title.text-center")).equalsIgnoreCase("All Products"));
        assertTrue(driver.findElements(PRODUCT_CARDS).size() > 0);
        click(By.cssSelector("a[href='/product_details/1']"));
        waitUrl("/product_details/1");
        String info = text(By.cssSelector(".product-information"));
        assertFalse(text(By.cssSelector(".product-information h2")).isBlank(), "Product name is empty");
        for (String field : new String[] {"Category:", "Rs.", "Availability:", "Condition:", "Brand:"}) {
            assertTrue(info.contains(field), "Missing on product page: " + field);
        }
    }

    @Test
    @DisplayName("TC09 - Search Product")
    void tc09_searchProduct() {
        open("/products");
        type(By.id("search_product"), "Top");
        click(By.id("submit_search"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).equalsIgnoreCase("Searched Products"));
        assertTrue(driver.findElements(PRODUCT_CARDS).size() > 0);
    }

    @Test
    @DisplayName("TC18 - View Category Products")
    void tc18_viewCategoryProducts() {
        open("/");
        assertTrue(isShown(By.cssSelector(".category-products"), 10));
        click(By.cssSelector("a[href='#Women']"));
        click(By.cssSelector("a[href='/category_products/1']"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).toUpperCase().contains("WOMEN - DRESS PRODUCTS"));
        click(By.cssSelector("a[href='#Men']"));
        click(By.cssSelector("a[href='/category_products/3']"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).toUpperCase().contains("MEN - TSHIRTS PRODUCTS"));
    }

    @Test
    @DisplayName("TC19 - View & Cart Brand Products")
    void tc19_viewBrandProducts() {
        open("/products");
        assertTrue(isShown(By.cssSelector(".brands_products"), 10));
        click(By.cssSelector("a[href='/brand_products/Polo']"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).toUpperCase().contains("BRAND - POLO PRODUCTS"));
        assertTrue(driver.findElements(PRODUCT_CARDS).size() > 0);
        click(By.cssSelector("a[href='/brand_products/H&M']"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).toUpperCase().contains("BRAND - H&M PRODUCTS"));
    }

    @Test
    @DisplayName("TC21 - Add review on product")
    void tc21_addReview() {
        open("/product_details/1");
        type(By.id("name"), "Team Zero");
        type(By.id("email"), "tz@mail.com");
        type(By.id("review"), "Great product, tested with Selenium");
        click(By.id("button-review"));
        assertTrue(text(By.cssSelector("#review-section .alert-success"))
                .contains("Thank you for your review."));
    }

    @Test
    @DisplayName("TC22 - Add to cart from Recommended items")
    void tc22_recommendedItems() {
        open("/");
        js("arguments[0].scrollIntoView({block:'center'});",
                driver.findElement(By.id("recommended-item-carousel")));
        assertTrue(text(By.cssSelector(".recommended_items h2")).equalsIgnoreCase("recommended items"));
        jsClick(By.cssSelector("#recommended-item-carousel .item.active a.add-to-cart"));
        visible(By.cssSelector("#cartModal .modal-content"));
        viewCartFromModal();
        assertTrue(cartRows() >= 1);
    }

    @Test
    @DisplayName("NEG07 - Search for a non-existing product shows no results")
    void neg07_searchNoResults() {
        open("/products");
        type(By.id("search_product"), "zzzzqqqq9999");
        click(By.id("submit_search"));
        assertTrue(text(By.cssSelector("h2.title.text-center")).equalsIgnoreCase("Searched Products"));
        assertEquals(0, driver.findElements(PRODUCT_CARDS).size());
    }

    @Test
    @DisplayName("NEG08 - Search with empty keyword does not crash")
    void neg08_searchEmpty() {
        open("/products");
        click(By.id("submit_search"));
        assertFalse(driver.getPageSource().toLowerCase().contains("exception"));
        assertTrue(driver.getCurrentUrl().contains("/products"));
    }

    @Test
    @DisplayName("NEG09 - Non-existing product page does not crash")
    void neg09_invalidProductId() {
        open("/product_details/999999");
        String src = driver.getPageSource().toLowerCase();
        assertFalse(src.contains("exception") || src.contains("traceback"));
    }
}
