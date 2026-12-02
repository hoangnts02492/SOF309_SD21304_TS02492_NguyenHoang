package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] PAGE OBJECT MODEL CHO GIỎ HÀNG, VOUCHER & ĐẶT HÀNG
 * Tương ứng các Locator trên #cartDrawer, #checkoutOverlay, #orderSuccessOverlay.
 * =========================================================================
 */
public class CartPage extends BasePage {

    private final By btnCartToggle = By.id("cartToggleBtn");
    private final By lblCartCount = By.id("cartCount");
    private final By cartDrawer = By.id("cartDrawer");
    private final By cartItemsContainer = By.id("cartItemsContainer");

    private final By txtVoucher = By.id("voucherInput");
    private final By btnApplyVoucher = By.id("applyVoucherBtn");
    private final By lblVoucherMsg = By.id("voucherMsg");
    private final By rowVoucherDiscount = By.id("voucherDiscountRow");
    private final By lblCartDiscount = By.id("cartDiscount");
    private final By lblCartTotal = By.id("cartTotalPrice");

    private final By btnCheckout = By.id("checkoutBtn");
    private final By checkoutOverlay = By.id("checkoutOverlay");
    private final By txtCustomerName = By.id("orderCustomerName");
    private final By txtCustomerPhone = By.id("orderCustomerPhone");
    private final By txtCustomerEmail = By.id("orderCustomerEmail");
    private final By txtCustomerAddress = By.id("orderCustomerAddress");
    private final By txtCustomerNote = By.id("orderCustomerNote");
    private final By btnSubmitOrder = By.xpath("//form[@id='checkoutForm']//button[@type='submit']");

    private final By orderSuccessOverlay = By.id("orderSuccessOverlay");
    private final By lblSuccessOrderCode = By.id("successOrderCode");
    private final By lblSuccessCustomerName = By.id("successCustomerName");
    private final By lblSuccessOrderTotal = By.id("successOrderTotal");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void waitForCartDrawerOpen() {
        wait.until(d -> {
            WebElement drawer = d.findElement(cartDrawer);
            String cls = drawer.getAttribute("class");
            return cls != null && !cls.contains("translate-x-full");
        });
    }

    public void openCartDrawer() {
        click(btnCartToggle);
        waitForCartDrawerOpen();
    }

    public String getCartCount() {
        return getText(lblCartCount);
    }

    public String getCartItemsText() {
        waitForCartDrawerOpen();
        return getText(cartItemsContainer);
    }

    public void applyVoucher(String code) {
        waitForCartDrawerOpen();
        String prevMsg = "";
        try {
            WebElement msgEl = driver.findElement(lblVoucherMsg);
            if (msgEl.isDisplayed()) {
                prevMsg = msgEl.getText().trim();
            }
        } catch (Exception ignored) {
        }
        type(txtVoucher, code);
        click(btnApplyVoucher);
        final String oldMsg = prevMsg;
        wait.until(d -> {
            WebElement el = d.findElement(lblVoucherMsg);
            String current = el.getText().trim();
            return el.isDisplayed() && !current.isEmpty() && !current.equals(oldMsg);
        });
    }

    public String getVoucherMessage() {
        return getText(lblVoucherMsg);
    }

    public boolean isDiscountRowDisplayed() {
        return isDisplayed(rowVoucherDiscount);
    }

    public String getDiscountText() {
        return getText(lblCartDiscount);
    }

    public String getCartTotalText() {
        return getText(lblCartTotal);
    }

    public void proceedToCheckout() {
        waitForCartDrawerOpen();
        click(btnCheckout);
        waitForVisible(checkoutOverlay);
        waitForVisible(txtCustomerName);
    }

    public void submitOrder(String name, String phone, String email, String address, String note) {
        type(txtCustomerName, name);
        type(txtCustomerPhone, phone);
        type(txtCustomerEmail, email);
        type(txtCustomerAddress, address);
        type(txtCustomerNote, note);
        click(btnSubmitOrder);
        waitForVisible(orderSuccessOverlay);
        waitForVisible(lblSuccessOrderCode);
    }

    public String getSuccessOrderCode() {
        return getText(lblSuccessOrderCode);
    }

    public String getSuccessCustomerName() {
        return getText(lblSuccessCustomerName);
    }

    public boolean isOrderSuccessDisplayed() {
        return isDisplayed(orderSuccessOverlay);
    }
}

