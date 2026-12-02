package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] PAGE OBJECT MODEL CHO TÌM KIẾM, BỘ LỌC & CHI TIẾT SẢN PHẨM
 * Tương ứng các Locator trên lưới #productGrid và #detailModalOverlay.
 * =========================================================================
 */
public class ProductPage extends BasePage {

    private final By txtSearch = By.id("searchInput");
    private final By ddlSort = By.id("sortSelect");
    private final By lblProductsCount = By.id("productsCountDisplay");
    private final By productCards = By.cssSelector("#productGrid .gaming-card");
    private final By firstProductTitle = By.cssSelector("#productGrid .gaming-card h4");
    private final By firstProductPrice = By.cssSelector("#productGrid .gaming-card span.text-base");

    private final By detailModalOverlay = By.id("detailModalOverlay");
    private final By lblModalTitle = By.id("modalTitle");
    private final By lblModalPrice = By.id("modalPrice");
    private final By tblModalSpecs = By.id("modalSpecsTable");
    private final By btnModalAddToCart = By.xpath("//div[@id='detailModalOverlay']//button[contains(., 'Thêm Vào Giỏ')]");
    private final By btnCloseDetail = By.id("closeDetailBtn");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void openHome(String baseUrl) {
        driver.get(baseUrl + "/");
        wait.until(d -> !d.findElements(productCards).isEmpty());
    }

    public void searchProduct(String keyword) {
        int initialCount = getProductCardCount();
        type(txtSearch, keyword);
        wait.until(d -> {
            List<WebElement> cards = d.findElements(productCards);
            return cards.size() != initialCount || (cards.size() > 0 && cards.get(0).getText().toLowerCase().contains(keyword.toLowerCase()));
        });
    }

    public void selectSort(String sortValue) {
        WebElement selectEl = waitForVisible(ddlSort);
        new Select(selectEl).selectByValue(sortValue);
        waitForVisible(lblProductsCount);
    }

    public String getProductsCountText() {
        return getText(lblProductsCount);
    }

    public int getProductCardCount() {
        return driver.findElements(productCards).size();
    }

    public String getFirstProductTitle() {
        return getText(firstProductTitle);
    }

    public long getFirstProductPriceValue() {
        String raw = getText(firstProductPrice).replaceAll("[^0-9]", "");
        return raw.isEmpty() ? 0L : Long.parseLong(raw);
    }

    public void openFirstProductDetail() {
        click(firstProductTitle);
        waitForVisible(detailModalOverlay);
        waitForVisible(lblModalTitle);
    }

    public String getModalTitle() {
        return getText(lblModalTitle);
    }

    public boolean isSpecsTableVisible() {
        return isDisplayed(tblModalSpecs);
    }

    public void addToCartFromDetailModal() {
        click(btnModalAddToCart);
        waitForInvisible(detailModalOverlay);
    }

    public void closeDetailModal() {
        click(btnCloseDetail);
        waitForInvisible(detailModalOverlay);
    }
}

