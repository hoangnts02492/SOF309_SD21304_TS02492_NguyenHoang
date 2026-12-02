package com.poly.sof309.ui.utils;

import com.poly.sof309.Sof309Application;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;

/**
 * =========================================================================
 * [Y4 - TUẦN 3 & 4] QUẢN LÝ WEBDRIVER & SERVER CỤC BỘ CHO SELENIUM
 * - Hỗ trợ mở Chrome giao diện thật ở máy Local.
 * - Tự động chuyển sang Chrome Headless (--headless=new) trên CI/CD hoặc -Dheadless=true.
 * - Tự động khởi động Spring Boot server (http://localhost:8080) nếu chưa chạy.
 * =========================================================================
 */
public class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static ConfigurableApplicationContext serverContext;
    private static final String BASE_URL = "http://localhost:8080";
    private static boolean shutdownHookRegistered = false;

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public static synchronized void ensureServerStarted() {
        if ((serverContext != null && serverContext.isActive()) || isServerRunning()) {
            return;
        }
        try {
            serverContext = SpringApplication.run(Sof309Application.class, "--server.port=8080");
            if (!shutdownHookRegistered) {
                Runtime.getRuntime().addShutdownHook(new Thread(DriverManager::stopServerIfStarted));
                shutdownHookRegistered = true;
            }
        } catch (RuntimeException ex) {
            if (!isServerRunning()) {
                throw ex;
            }
            return;
        }
        long deadline = System.currentTimeMillis() + 20_000;
        while (System.currentTimeMillis() < deadline) {
            if (isServerRunning()) {
                return;
            }
            try {
                Thread.sleep(250);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public static synchronized void stopServerIfStarted() {
        if (serverContext != null) {
            serverContext.close();
            serverContext = null;
        }
    }

    private static boolean isServerRunning() {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL("http://127.0.0.1:8080/api/stats").openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            int code = conn.getResponseCode();
            return code >= 200 && code < 500;
        } catch (IOException e) {
            return false;
        }
    }

    public static WebDriver initDriver() {
        ChromeOptions options = new ChromeOptions();
        boolean isCi = Boolean.parseBoolean(System.getenv("CI"));
        boolean isHeadlessProp = Boolean.parseBoolean(System.getProperty("headless", "false"));

        if (isCi || isHeadlessProp) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
