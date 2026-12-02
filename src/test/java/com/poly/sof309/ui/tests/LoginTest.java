package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.listeners.TestListener;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - TUẦN 3 & 4] KỊCH BẢN SELENIUM + TESTNG CHO ĐĂNG NHẬP & ĐĂNG KÝ
 * - Áp dụng Data-Driven Testing với @DataProvider ("loginAccounts").
 * - Phân nhóm TestNG: groups = {"smoke"} và groups = {"regression"}.
 * - Tích hợp TestListener tự động chụp ảnh màn hình nếu thất bại.
 * =========================================================================
 */
@Listeners(TestListener.class)
public class LoginTest extends BaseUiTest {

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][]{
                {"admin", "123", true},
                {"hoangnguyen", "12345678@A", true},
                {"admin", "wrongPass", false},
                {"khong_ton_tai", "123", false}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = {"smoke"})
    public void testLoginDataDriven(String username, String password, boolean expectedSuccess) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);
        loginPage.login(username, password);

        if (expectedSuccess) {
            Assert.assertTrue(loginPage.waitForLoginSuccessRedirect(),
                    "Đăng nhập hợp lệ phải chuyển hướng về trang chủ kèm login_success=1");
        } else {
            String errMsg = loginPage.getErrorMessage();
            Assert.assertTrue(errMsg.contains("không chính xác"),
                    "Đăng nhập sai phải hiển thị thông báo lỗi hợp lệ, nhận được: " + errMsg);
        }
    }

    @Test(groups = {"regression"})
    public void testRegisterAndLogoutViaModal() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.openHome(baseUrl);

        registerPage.openAuthModal();
        registerPage.switchToRegisterForm();
        registerPage.register("Nguyễn Hoàng", "hoang.ts02492@poly.edu.vn", "0987654321", "Pass@1234");

        Assert.assertEquals(registerPage.getAccountLabel(), "Nguyễn Hoàng",
                "Sau khi đăng ký thành công, nhãn tài khoản phải hiển thị tên người dùng");

        registerPage.logout();
        Assert.assertEquals(registerPage.getAccountLabel(), "Tài khoản",
                "Sau khi đăng xuất, nhãn tài khoản phải quay về 'Tài khoản'");
    }
}
