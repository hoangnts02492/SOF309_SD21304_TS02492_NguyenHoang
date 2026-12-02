package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * =========================================================================
 * [Y4 - TUẦN 4] TESTNG LISTENER TỰ ĐỘNG CHỤP ẢNH MÀN HÌNH KHI TEST FAIL
 * Lưu ảnh PNG vào thư mục screenshots/ để phục vụ debug và GitHub Artifacts.
 * =========================================================================
 */
public class TestListener implements ITestListener {

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            return null;
        }
        try {
            Path screenshotDir = Paths.get("screenshots");
            if (!Files.exists(screenshotDir)) {
                Files.createDirectories(screenshotDir);
            }
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = testName + "_" + System.currentTimeMillis() + ".png";
            Path dest = screenshotDir.resolve(fileName);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[Screenshot] Đã chụp ảnh lỗi tại: " + dest.toAbsolutePath());
            return dest.toString();
        } catch (IOException | RuntimeException e) {
            System.err.println("[Screenshot] Không thể chụp ảnh màn hình: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            captureScreenshot(driver, result.getName());
        }
    }
}

