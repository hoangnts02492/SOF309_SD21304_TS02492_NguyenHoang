package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4 - TUẦN 3] PAGE OBJECT MODEL CHO MODAL ĐĂNG KÝ / ĐĂNG NHẬP TRANG CHỦ
 * Tương ứng các Locator trên #authModalOverlay trong index.html.
 * =========================================================================
 */
public class RegisterPage extends BasePage {

    private final By btnAccount = By.id("accountBtn");
    private final By lblAccount = By.id("accountLabel");
    private final By authModalOverlay = By.id("authModalOverlay");
    private final By lnkSwitchToRegister = By.id("switchToRegister");
    private final By lnkSwitchToLogin = By.id("switchToLogin");

    private final By txtRegName = By.id("regName");
    private final By txtRegEmail = By.id("regEmail");
    private final By txtRegPhone = By.id("regPhone");
    private final By txtRegPassword = By.id("regPassword");
    private final By btnRegisterSubmit = By.xpath("//form[@id='registerForm']//button[@type='submit']");

    private final By userDropdown = By.id("userDropdown");
    private final By btnLogout = By.id("logoutBtn");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void openHome(String baseUrl) {
        driver.get(baseUrl + "/");
        waitForVisible(btnAccount);
    }

    public void openAuthModal() {
        click(btnAccount);
        waitForVisible(authModalOverlay);
    }

    public void switchToRegisterForm() {
        click(lnkSwitchToRegister);
        waitForVisible(txtRegName);
    }

    public void switchToLoginForm() {
        click(lnkSwitchToLogin);
        waitForVisible(By.id("loginEmail"));
    }

    public void register(String fullName, String email, String phone, String password) {
        type(txtRegName, fullName);
        type(txtRegEmail, email);
        type(txtRegPhone, phone);
        type(txtRegPassword, password);
        click(btnRegisterSubmit);
        waitForInvisible(authModalOverlay);
    }

    public String getAccountLabel() {
        return getText(lblAccount);
    }

    public void logout() {
        click(btnAccount);
        waitForVisible(userDropdown);
        click(btnLogout);
        wait.until(d -> "Tài khoản".equals(getAccountLabel()));
    }
}

