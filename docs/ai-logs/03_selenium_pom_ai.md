# NHẬT KÝ TƯƠNG TÁC AI: XÂY DỰNG SELENIUM POM & TESTNG NÂNG CAO (Y6 - ĐIỂM A)
> **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI  
> **Sinh viên thực hiện:** Nguyễn Hoàng | **MSSV:** TS02492 | **Lớp:** SD21304  
> **Dự án:** Conbovuive Gear - Website Thương Mại Điện Tử Gaming Gear & Phần Cứng PC  
> **Giai đoạn:** Tuần 3 & Tuần 4 - Hoàn thiện Y4 (Selenium POM + TestNG Data-Driven, Groups, ITestListener)  
> **Ngày thực hiện:** 02/12/2026  

---

## 1. NGỮ CẢNH & MỤC TIÊU (CONTEXT & OBJECTIVES)
* **Ngữ cảnh dự án:**
  Sau khi hoàn tất tầng Unit Test Controller bằng JUnit 5 ở Tuần 2 (`100% Pass`), hệ thống Web Conbovuive Gear (`src/main/resources/static/`) đã sẵn sàng ở địa chỉ `http://localhost:8080`. Bước sang Tuần 3 và Tuần 4, cần xây dựng bộ kiểm thử tự động giao diện (UI Automation Test) hoàn chỉnh đáp ứng **Milestone Y4**.
* **Mục tiêu kỹ thuật:**
  1. Thiết kế kiến trúc **Page Object Model (POM)** phân tách hoàn toàn Locator và Logic kiểm thử trong `src/test/java/com/poly/sof309/ui/pages/`:
     * `BasePage.java`: Đóng gói `WebDriverWait` (10s) và `ExpectedConditions`, không dùng `Thread.sleep()`.
     * `LoginPage.java`: Kiểm thử màn hình `/login` (`login.html`).
     * `RegisterPage.java`: Kiểm thử Modal đăng ký/đăng xuất trên Trang chủ (`index.html`).
     * `ProductPage.java`: Kiểm thử tìm kiếm, sắp xếp giá, mở Modal chi tiết sản phẩm.
     * `CartPage.java`: Kiểm thử khay giỏ hàng, áp mã giảm giá và quy trình đặt hàng Checkout.
  2. Nâng cấp **TestNG Framework** chuyên nghiệp:
     * Phân nhóm `groups = {"smoke"}` và `groups = {"regression"}` kèm `dependsOnMethods`.
     * Data-Driven Testing bằng `@DataProvider(name = "loginAccounts")`.
     * Tích hợp `ITestListener` (`TestListener.java`) tự động chụp ảnh màn hình lỗi lưu vào `screenshots/`.
     * Tự động hóa khởi động Spring Boot server trong `DriverManager.java` và hỗ trợ chế độ `--headless=new` trên CI/CD.

---

## 2. CÂU LỆNH ĐÃ GỬI CHO AI (PROMPT)

```text
Bạn là chuyên gia Selenium WebDriver và TestNG Automation Architect.
Dựa trên mã nguồn giao diện thực tế (index.html, login.html, js/app.js, js/auth.js, js/cart.js) và bảng TEST_CASES.md của dự án Conbovuive Gear:
1. Xây dựng khung Selenium Page Object Model (POM) chuẩn trong src/test/java/com/poly/sof309/ui/pages/ gồm BasePage, LoginPage, RegisterPage, ProductPage, CartPage.
2. Tuyệt đối dùng WebDriverWait & ExpectedConditions thay cho Thread.sleep().
3. Tạo DriverManager hỗ trợ Chrome thực tế ở máy local và --headless=new khi chạy CI=true; tự động khởi chạy Spring Boot server ở cổng 8080 nếu chưa bật.
4. Viết các kịch bản TestNG trong src/test/java/com/poly/sof309/ui/tests/ (LoginTest, ShopFlowTest) áp dụng @DataProvider, groups ("smoke", "regression"), dependsOnMethods.
5. Tạo TestListener implements ITestListener tự động chụp ảnh màn hình lưu vào thư mục screenshots/ khi có ca kiểm thử thất bại, và cấu hình đầy đủ file testng.xml ở thư mục gốc.
```

---

## 3. KẾT QUẢ DO AI SINH RA & TỐI ƯU CỦA SINH VIÊN (REVIEWS & MODIFICATIONS)

### 3.1. Đối chiếu và sửa lỗi Locator thực tế so với đặc tả ban đầu
Khi đối chiếu trực tiếp mã nguồn `index.html` và `js/app.js`:
1. **Nút Thêm vào giỏ trong Modal chi tiết sản phẩm:**
   * *Dự kiến ban đầu:* ID `#modalAddToCartBtn`.
   * *Thực tế trong `index.html`:* Nút sử dụng `onclick="window.modalAddToCart()"` và không gắn `id`.
   * *Điều chỉnh:* Cập nhật locator thành XPath tương đối `//div[@id='detailModalOverlay']//button[contains(., 'Thêm Vào Giỏ')]` để click chuẩn xác.
2. **Xử lý hiệu ứng đóng mở Drawer & Modal bất đồng bộ:**
   * `cartDrawer` dùng class Tailwind `translate-x-full` để ẩn/hiện, còn `detailModalOverlay` mất 300ms chuyển `opacity-0` trước khi thêm `hidden`.
   * *Giải pháp:* Dùng `wait.until(d -> !d.findElement(cartDrawer).getAttribute("class").contains("translate-x-full"))` và `waitForInvisible(detailModalOverlay)` nhằm triệt tiêu 100% lỗi `ElementClickInterceptedException`.
3. **Thứ tự vòng đời chụp ảnh lỗi TestNG (`@AfterMethod` vs `ITestListener`):**
   * Trong TestNG, `@AfterMethod` chạy trước `onTestFailure()`. Nếu đóng trình duyệt trong `@AfterMethod` trước khi listener chạy thì `getDriver()` sẽ bị `null`.
   * *Giải pháp:* Bổ sung kiểm tra `result.getStatus() == ITestResult.FAILURE` ngay trong `@AfterMethod` trước khi gọi `DriverManager.quitDriver()`, đồng thời vẫn giữ nguyên hook trong `TestListener.onTestFailure()`.
4. **Cấu hình `testng-engine` cho Maven Surefire:**
   * Giúp một lệnh `mvn test` duy nhất tự động chạy cả **Unit Test JUnit 5/4** lẫn **Selenium + TestNG UI Tests** trên trình duyệt Chrome thật.

---

## 4. TỔNG HỢP CÁC FILE ĐÃ TRIỂN KHAI CHO SELENIUM POM & TESTNG

| Thành phần | Đường dẫn | Vai trò |
| :--- | :--- | :--- |
| **Driver & Server** | `src/test/java/.../ui/utils/DriverManager.java` | Quản lý Chrome WebDriver (Local GUI / CI Headless) & Spring Boot auto-start |
| **TestNG Listener** | `src/test/java/.../ui/listeners/TestListener.java` | Lắng nghe sự kiện lỗi và chụp ảnh màn hình lưu vào `screenshots/` |
| **Page Objects (POM)** | `src/test/java/.../ui/pages/BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`, `CartPage.java` | Quản lý Locator & Wait chuẩn POM cho toàn bộ web |
| **UI Test Scripts** | `src/test/java/.../ui/tests/BaseUiTest.java`, `LoginTest.java`, `ShopFlowTest.java` | Kịch bản TestNG với `@DataProvider`, `groups`, `dependsOnMethods` |
| **Suite Config** | `testng.xml` | Khai báo Listener và điều phối chạy toàn bộ Suite TestNG |

