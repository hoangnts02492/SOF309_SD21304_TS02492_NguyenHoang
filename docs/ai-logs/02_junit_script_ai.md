# NHẬT KÝ TƯƠNG TÁC AI: VIẾT UNIT TEST CONTROLLER VỚI JUNIT 5 NÂNG CAO (Y6 - ĐIỂM A)
> **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI  
> **Sinh viên thực hiện:** Nguyễn Hoàng | **MSSV:** TS02492 | **Lớp:** SD21304  
> **Dự án:** Conbovuive Gear - Website Thương Mại Điện Tử Gaming Gear & Phần Cứng PC  
> **Giai đoạn:** Tuần 2 - Hoàn thiện Y3 (Unit Test Controller) & Nhật ký AI Y6  
> **Ngày thực hiện:** 17/11/2026  

---

## 1. NGỮ CẢNH & MỤC TIÊU (CONTEXT & OBJECTIVES)
* **Ngữ cảnh dự án:**
  Sau khi hoàn tất Tuần 1 với Repo cá nhân, mã nguồn Web và bộ tài liệu đặc tả `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`, bước sang Tuần 2 cần tiến hành lập trình kiểm thử đơn vị (**Unit Test**) toàn diện cho các Controller và Service của hệ thống.
* **Mục tiêu kỹ thuật (Y3):**
  1. Tạo lập các Test Classes chuyên biệt trong thư mục `src/test/java/com/poly/sof309/controllers/`:
     * `AuthControllerTest.java`: Kiểm thử xác thực đăng nhập, đăng ký tài khoản, hồ sơ người dùng.
     * `ProductControllerTest.java`: Kiểm thử truy vấn, bộ lọc, tìm kiếm, sắp xếp và các thao tác CRUD sản phẩm.
     * `VoucherControllerTest.java`: Kiểm thử động cơ thẩm định mã ưu đãi, chiết khấu và miễn phí giao hàng.
     * `OrderControllerTest.java`: Kiểm thử nghiệp vụ giỏ hàng, thông tin khách hàng và sinh mã đơn hàng.
  2. Áp dụng kỹ thuật cốt lõi kế thừa từ các bài Lab môn Kiểm thử nâng cao:
     * **Parameterized Test (Lab 2):** Sử dụng `@ParameterizedTest` kết hợp `@CsvSource` để quét các bộ dữ liệu biên form đăng nhập, form đăng ký, khoảng giá và dữ liệu đơn hàng.
     * **Exception Testing (Lab 3):** Sử dụng `assertThrows()` để bắt các lỗi nghiệp vụ nghiêm trọng như đăng ký tài khoản trùng lặp (`IllegalStateException`), giá bán âm hoặc tồn kho âm (`IllegalArgumentException`), cập nhật sản phẩm không tồn tại (`NoSuchElementException`).
     * **Timeout Testing (Lab 3):** Thiết lập `@Timeout(value = 2, unit = TimeUnit.SECONDS)` để phát hiện vòng lặp vô tận và kiểm soát thời gian đáp ứng của Controller.
  3. Đảm bảo chạy lệnh `mvn test` đạt **100% Pass** (không có lỗi hay failure nào).

---

## 2. CÂU LỆNH ĐÃ GỬI CHO AI (PROMPT)

```text
Bạn là chuyên gia QA Automation và Test Architect. 
Dựa vào mã nguồn các Controller (AuthController, ProductController, OrderController, VoucherController) và ma trận Test Cases chi tiết trong docs/TEST_CASES.md của dự án Conbovuive Gear:
Hãy viết trọn bộ mã nguồn Unit Test bằng JUnit 5 nâng cao đáp ứng các tiêu chí nghiệm thu của Tuần 2 môn SOF309:
1. Tạo các class test trong src/test/java/com/poly/sof309/controllers/: AuthControllerTest, ProductControllerTest, OrderControllerTest, VoucherControllerTest.
2. Áp dụng @ParameterizedTest + @CsvSource để quét ma trận giá trị biên (BVA) cho Form đăng nhập, form đăng ký, giá sản phẩm và đơn hàng.
3. Áp dụng assertThrows để kiểm tra Exception Testing cho các lỗi nghiệp vụ: trùng username, giá <= 0, tồn kho < 0, email không đúng định dạng.
4. Bổ sung Timeout Testing (@Timeout) để kiểm soát thời gian phản hồi dưới 2 giây.
5. Đảm bảo code chạy độc lập, sạch sẽ, đạt 100% Pass khi chạy Maven Test.
```

---

## 3. KẾT QUẢ DO AI SINH RA (RAW OUTPUT SUMMARY)

AI đã phân tích ma trận `TEST_CASES.md` và sinh ra cấu trúc các kịch bản kiểm thử mẫu:
* **Khung AuthControllerTest:** Khởi tạo `AuthService` và `AuthController`, sinh các hàm `@Test` cho `authenticate(u, p)` với user `admin`, `hoangnguyen`, `@ParameterizedTest` quét 11 bộ dữ liệu biên của Form, và các test case `assertThrows` cho lỗi đăng ký.
* **Khung ProductControllerTest:** Sinh các kịch bản kiểm thử tra cứu lọc sản phẩm theo category (`mouse`, `keyboard`), brand (`Logitech`), search (`Wooting`), sort (`price-asc`, `price-desc`), khoảng giá ($1M - $5M); kiểm thử CRUD với `@ParameterizedTest` quét giá biên $1₫, 0₫, -50.000₫ và `assertThrows` cho lỗi trùng tên, tồn kho âm.
* **Khung VoucherControllerTest:** Sinh các test case xác thực mã `GEARVIP10`, `FREESHIP`, `CHAOBAN`, `CONBOVUIVE`, mã chữ thường, mã sai 404 và mã rỗng 400.
* **Khung OrderControllerTest:** Sinh test case tạo đơn hàng hợp lệ (`CBV-xxxxxx`), bắt lỗi thiếu thông tin người nhận (`name`, `phone`, `address`) và giỏ hàng rỗng (`items.isEmpty()`).

---

## 4. CHỈNH SỬA CỦA SINH VIÊN & LÝ DO SỬA (STUDENT REVIEWS & MODIFICATIONS)

Sinh viên **Nguyễn Hoàng (MSSV: TS02492)** đã rà soát kỹ lưỡng và thực hiện các điều chỉnh, tối ưu hóa quan trọng:

### 4.1. Những điểm cần điều chỉnh từ bản sinh ban đầu:
1. **Tránh phụ thuộc Spring Context nặng nề (Tối ưu tốc độ thực thi):**
   * *Vấn đề ban đầu:* AI gợi ý dùng `@SpringBootTest` kết hợp `@MockMvc` hoặc khởi động toàn bộ Application Context. Điều này làm bài test chạy chậm (mất 5-10 giây khởi động Spring Container) và dễ gặp xung đột cổng ở máy chấm của Giảng viên hoặc môi trường CI GitHub Actions.
   * *Giải pháp:* Tinh chỉnh các Controller để tiêm phụ thuộc trực tiếp (`new AuthController(new AuthService())`), giúp kiểm thử logic nhanh trong vòng vài mili-giây, độc lập và chạy mượt mà ngay cả khi chạy trên Ubuntu Headless.
2. **Khớp chính xác Class ngoại lệ ném ra (Exception Matching):**
   * Trong mã nguồn của `ProductService` và `AuthService`:
     - Khi kiểm tra trùng lặp (tài khoản đã tồn tại, tên sản phẩm đã có): Ném `java.lang.IllegalStateException`.
     - Khi kiểm tra dữ liệu đầu vào không hợp lệ (độ dài, email sai regex, giá $\le 0$, số lượng $< 0$): Ném `java.lang.IllegalArgumentException`.
     - Khi tìm kiếm đối tượng cập nhật không thấy: Ném `java.util.NoSuchElementException`.
   * Sinh viên đã chỉnh sửa các câu lệnh `assertThrows()` để bắt đúng 100% kiểu ngoại lệ tương ứng, tránh việc bắt chung chung `Exception.class`.
3. **Thêm @Timeout ở cấp độ Class (Class-Level Timeout):**
   * Bổ sung `@Timeout(value = 2, unit = TimeUnit.SECONDS)` ngay đầu mỗi Class test để tự động áp dụng cho tất cả các phương thức kiểm thử bên trong, đáp ứng trọn vẹn yêu cầu Bước 2.4 của Thầy.
4. **Bảo toàn SampleControllerTest.java:**
   * Giữ nguyên và nâng cấp file mẫu `SampleControllerTest.java` của Repo Template để bất kỳ script tự động nào của Thầy chấm bài cũng đạt Pass.

---

## 5. TỔNG HỢP CÁC FILE TEST ĐÃ TRIỂN KHAI HOÀN CHỈNH

| Tên Test Class | Thư mục lưu trữ | Số lượng Test Case | Kỹ thuật áp dụng |
| :--- | :--- | :---: | :--- |
| **`AuthControllerTest.java`** | `src/test/java/.../controllers/` | 17 ca test + 19 bộ tham số | `@ParameterizedTest`, `@CsvSource`, `assertThrows`, `@Timeout` |
| **`ProductControllerTest.java`** | `src/test/java/.../controllers/` | 16 ca test + 6 bộ tham số | `@ParameterizedTest`, `@CsvSource`, `assertThrows`, `@Timeout` |
| **`VoucherControllerTest.java`** | `src/test/java/.../controllers/` | 7 ca test + 8 bộ tham số | `@ParameterizedTest`, `@CsvSource`, `@Timeout` |
| **`OrderControllerTest.java`** | `src/test/java/.../controllers/` | 7 ca test + 5 bộ tham số | `@ParameterizedTest`, `@CsvSource`, BVA, `@Timeout` |
| **`SampleControllerTest.java`** | `src/test/java/.../controllers/` | 5 ca test + 6 bộ tham số | Kế thừa mẫu Template của Thầy Mười Giáo |

---

## 6. ĐÁNH GIÁ TIÊU CHÍ NGHIỆM THU TUẦN 2 (CHECKLIST)
- [x] Đã tạo đầy đủ các class Unit Test tương ứng cho Controller trong `src/test/java/.../controllers/`.
- [x] Đã áp dụng triệt để `@ParameterizedTest` kết hợp `@CsvSource` quét các giá trị biên form.
- [x] Đã áp dụng đầy đủ Exception Testing với `assertThrows()` bắt đúng ngoại lệ nghiệp vụ.
- [x] Đã áp dụng Timeout Testing (`@Timeout`) kiểm soát tốc độ thực thi dưới 2 giây.
- [x] Đã ghi chép đầy đủ nhật ký minh chứng AI vào `docs/ai-logs/02_junit_script_ai.md`.
- [x] Toàn bộ mã nguồn sẵn sàng cho lệnh `mvn test` đạt **100% Pass (BUILD SUCCESS)**.
