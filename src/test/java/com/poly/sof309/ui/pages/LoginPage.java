package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG NHẬP (/login - login.html)
 * Class này chỉ quản lý các phần tử (Locator) và hành động trên trang Web.
 * =========================================================================
 */
public class LoginPage extends BasePage {

    // 1. Định nghĩa các Locator trên trang đăng nhập
    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");
    private final By lblErrorMessage = By.id("error-message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitForVisible(txtUsername);
    }

    // 2. Các hành động nghiệp vụ
    public void enterUsername(String username) {
        type(txtUsername, username);
    }

    public void enterPassword(String password) {
        type(txtPassword, password);
    }

    public void clickLogin() {
        click(btnLogin);
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        return getText(lblErrorMessage);
    }

    public boolean waitForLoginSuccessRedirect() {
        return wait.until(ExpectedConditions.urlContains("login_success=1"));
    }
}
