package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.listeners.TestListener;
import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

/**
 * =========================================================================
 * [Y4] LỚP CƠ SỞ CHO TOÀN BỘ KỊCH BẢN SELENIUM + TESTNG UI TEST
 * - Đảm bảo Web Server Spring Boot đang chạy trước khi mở trình duyệt.
 * - Khởi tạo WebDriver sạch trước mỗi ca test và tự chụp ảnh nếu test lỗi.
 * =========================================================================
 */
public abstract class BaseUiTest {

    protected WebDriver driver;
    protected String baseUrl;

    @BeforeClass(alwaysRun = true)
    public void startWebServer() {
        DriverManager.ensureServerStarted();
        baseUrl = DriverManager.getBaseUrl();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {
        driver = DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            TestListener.captureScreenshot(driver, result.getName());
        }
        DriverManager.quitDriver();
    }

    @AfterClass(alwaysRun = true)
    public void cleanUpSuite() {
        DriverManager.quitDriver();
    }
}

