package com.poly.sof309.controllers;

import com.poly.sof309.models.ApiResponse;
import com.poly.sof309.models.LoginRequest;
import com.poly.sof309.models.RegisterRequest;
import com.poly.sof309.models.User;
import com.poly.sof309.services.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3 - TUẦN 2] UNIT TEST CHO AUTHCONTROLLER & AUTHSERVICE (JUNIT 5)
 * Kế thừa kỹ thuật:
 * - Parameterized Test (Lab 2): Phân tích giá trị biên BVA cho Form
 * - Exception Testing (Lab 3): assertThrows kiểm tra vi phạm nghiệp vụ
 * - Timeout Testing (Lab 3): Đảm bảo thời gian phản hồi < 2 giây
 * =========================================================================
 */
@Timeout(value = 2, unit = TimeUnit.SECONDS)
public class AuthControllerTest {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    public void setUp() {
        authService = new AuthService();
        authController = new AuthController(authService);
    }

    // =====================================================================
    // 1. NHÓM TEST XÁC THỰC ĐĂNG NHẬP (LOGIN)
    // =====================================================================

    @Test
    @DisplayName("TC_AUTH_01: Đăng nhập thành công với tài khoản admin quản trị")
    public void testLoginSuccessAdmin() {
        boolean isValid = authController.authenticate("admin", "123");
        assertTrue(isValid, "Tài khoản admin/123 phải xác thực thành công");
    }

    @Test
    @DisplayName("TC_AUTH_02: Đăng nhập thành công với tài khoản sinh viên cá nhân")
    public void testLoginSuccessStudent() {
        boolean isValid = authController.authenticate("hoangnguyen", "12345678@A");
        assertTrue(isValid, "Tài khoản sinh viên hoangnguyen phải xác thực thành công");
    }

    @Test
    @DisplayName("TC_AUTH_03: Đăng nhập không phân biệt chữ hoa chữ thường của username")
    public void testLoginCaseInsensitiveUsername() {
        boolean isValidUpper = authController.authenticate("ADMIN", "123");
        boolean isValidMixed = authController.authenticate("Admin", "123");
        assertTrue(isValidUpper, "Username chữ hoa ADMIN vẫn phải đăng nhập được");
        assertTrue(isValidMixed, "Username hỗn hợp Admin vẫn phải đăng nhập được");
    }

    @Test
    @DisplayName("TC_AUTH_04: Đăng nhập thất bại do sai mật khẩu")
    public void testLoginFailedWrongPassword() {
        boolean isValid = authController.authenticate("admin", "WrongPass123");
        assertFalse(isValid, "Mật khẩu sai không được phép đăng nhập thành công");
    }

    @Test
    @DisplayName("TC_AUTH_05: Đăng nhập thất bại do tài khoản không tồn tại")
    public void testLoginFailedNonExistentUser() {
        boolean isValid = authController.authenticate("khong_ton_tai", "123");
        assertFalse(isValid, "Tài khoản không tồn tại phải trả về false");
    }

    @Test
    @DisplayName("TC_AUTH_06: Đăng nhập thất bại khi để trống mật khẩu (Biên rỗng)")
    public void testLoginFailedEmptyPassword() {
        boolean isValid = authController.authenticate("admin", "");
        assertFalse(isValid, "Mật khẩu để trống phải trả về false");
    }

    @Test
    @DisplayName("TC_AUTH_07: Đăng nhập thất bại khi để trống cả username và password")
    public void testLoginFailedEmptyCredentials() {
        boolean isValid = authController.authenticate("", "");
        assertFalse(isValid, "Username và password rỗng phải trả về false");
    }

    @Test
    @DisplayName("TC_AUTH_08: Đăng nhập thất bại khi username hoặc password chỉ chứa khoảng trắng")
    public void testLoginFailedWhitespaceCredentials() {
        boolean isValid = authController.authenticate("   ", "   ");
        assertFalse(isValid, "Chuỗi chỉ chứa dấu cách phải bị loại bỏ");
    }

    // =====================================================================
    // 2. PARAMETERIZED TEST QUÉT MA TRẬN GIÁ TRỊ BIÊN FORM (LAB 2)
    // =====================================================================

    @ParameterizedTest(name = "TC_AUTH_PARAM_{index}: user=''{0}'', pass=''{1}'' -> kỳ vọng={2}")
    @CsvSource({
            "admin, 123, true",
            "ADMIN, 123, true",
            "hoangnguyen, 12345678@A, true",
            "customer, Password@123, true",
            "admin, wrongpassword, false",
            "wronguser, 123, false",
            "'', 123, false",
            "admin, '', false",
            "'', '', false",
            "'   ', 123, false",
            "admin, '   ', false"
    })
    @DisplayName("TC_AUTH_09: [Parameterized] Quét ma trận kiểm thử biên form đăng nhập")
    public void testLoginMatrixParameterized(String username, String password, boolean expectedResult) {
        boolean actual = authController.authenticate(username, password);
        assertEquals(expectedResult, actual, "Kết quả đăng nhập với user=" + username + " không như kỳ vọng");
    }

    @ParameterizedTest(name = "TC_AUTH_REG_PARAM_{index}: user=''{0}'', email=''{1}'', pass=''{2}'', confirm=''{3}'' -> hợp lệ={4}")
    @CsvSource({
            "gamer2026, valid@gmail.com, Pass123, Pass123, true",
            "abc, abc@gmail.com, 123, 123, true",
            "abcdefghij1234567890, len20@gmail.com, Pass123, Pass123, true",
            "ab, valid@gmail.com, Pass123, Pass123, false",
            "abcdefghij12345678901, valid@gmail.com, Pass123, Pass123, false",
            "newuser, sai_dinh_dang_email, Pass123, Pass123, false",
            "newuser, valid@gmail.com, 12, 12, false",
            "newuser, valid@gmail.com, Pass123, KhacPass123, false"
    })
    @DisplayName("TC_AUTH_09B: [Parameterized] Quét ma trận kiểm thử biên form đăng ký tài khoản")
    public void testRegisterMatrixParameterized(String username, String email, String pass, String confirm, boolean expectedValid) {
        RegisterRequest req = new RegisterRequest(username, email, pass, confirm, "Nguyễn Văn Test");
        if (expectedValid) {
            User u = authService.register(req);
            assertNotNull(u);
            assertEquals(username, u.getUsername());
        } else {
            assertThrows(IllegalArgumentException.class, () -> authService.register(req));
        }
    }

    // =====================================================================
    // 3. NHÓM TEST ĐĂNG KÝ VÀ BẮT NGOẠI LỆ (EXCEPTION TESTING - LAB 3)
    // =====================================================================

    @Test
    @DisplayName("TC_AUTH_10: Đăng ký tài khoản thành công với thông tin hợp lệ")
    public void testRegisterSuccess() {
        RegisterRequest req = new RegisterRequest("gamer2026", "gamer@gmail.com", "Pass123", "Pass123", "Game Thủ Mới");
        User user = authService.register(req);

        assertNotNull(user);
        assertEquals("gamer2026", user.getUsername());
        assertEquals("gamer@gmail.com", user.getEmail());
        assertEquals("USER", user.getRole());
    }

    @Test
    @DisplayName("TC_AUTH_11: [Exception] Đăng ký thất bại khi username có độ dài = 2 (< 3 ký tự)")
    public void testRegisterUsernameTooShortThrowsException() {
        RegisterRequest req = new RegisterRequest("ab", "ab@gmail.com", "Pass123", "Pass123", "Tên Ngắn");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            authService.register(req);
        });
        assertTrue(ex.getMessage().contains("từ 3 đến 20 ký tự"));
    }

    @Test
    @DisplayName("TC_AUTH_12: Đăng ký thành công với username độ dài = 3 (Điểm biên dưới)")
    public void testRegisterUsernameMinBoundaryValid() {
        RegisterRequest req = new RegisterRequest("abc", "min3@gmail.com", "Pass123", "Pass123", "Min Boundary");
        User user = authService.register(req);
        assertNotNull(user);
        assertEquals("abc", user.getUsername());
    }

    @Test
    @DisplayName("TC_AUTH_13: Đăng ký thành công với username độ dài = 20 (Điểm biên trên)")
    public void testRegisterUsernameMaxBoundaryValid() {
        RegisterRequest req = new RegisterRequest("abcdefghij1234567890", "max20@gmail.com", "Pass123", "Pass123", "Max Boundary");
        User user = authService.register(req);
        assertNotNull(user);
        assertEquals(20, user.getUsername().length());
    }

    @Test
    @DisplayName("TC_AUTH_14: [Exception] Đăng ký thất bại khi username độ dài = 21 (> 20 ký tự)")
    public void testRegisterUsernameTooLongThrowsException() {
        RegisterRequest req = new RegisterRequest("abcdefghij12345678901", "over20@gmail.com", "Pass123", "Pass123", "Too Long");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            authService.register(req);
        });
        assertTrue(ex.getMessage().contains("từ 3 đến 20 ký tự"));
    }

    @Test
    @DisplayName("TC_AUTH_15: [Exception] Đăng ký thất bại khi tài khoản đã tồn tại (Duplicate User)")
    public void testRegisterDuplicateUsernameThrowsException() {
        RegisterRequest req = new RegisterRequest("admin", "admin_new@gmail.com", "Pass123", "Pass123", "Trùng Admin");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            authService.register(req);
        });
        assertTrue(ex.getMessage().contains("đã được sử dụng"));
    }

    @Test
    @DisplayName("TC_AUTH_16: [Exception] Đăng ký thất bại khi định dạng email sai")
    public void testRegisterInvalidEmailThrowsException() {
        RegisterRequest req = new RegisterRequest("testuser", "sai-dinh-dang-email", "Pass123", "Pass123", "Sai Email");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            authService.register(req);
        });
        assertTrue(ex.getMessage().contains("Email không đúng định dạng"));
    }

    @Test
    @DisplayName("TC_AUTH_17: [Exception] Đăng ký thất bại khi mật khẩu quá ngắn (< 3 ký tự)")
    public void testRegisterPasswordTooShortThrowsException() {
        RegisterRequest req = new RegisterRequest("testuser", "test@gmail.com", "12", "12", "Mật Khẩu Ngắn");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            authService.register(req);
        });
        assertTrue(ex.getMessage().contains("quá ngắn"));
    }

    @Test
    @DisplayName("TC_AUTH_18: [Exception] Đăng ký thất bại khi xác nhận mật khẩu không trùng khớp")
    public void testRegisterPasswordMismatchThrowsException() {
        RegisterRequest req = new RegisterRequest("testuser", "test@gmail.com", "Pass123", "PassKhac456", "Mật Khẩu Lệch");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            authService.register(req);
        });
        assertTrue(ex.getMessage().contains("không trùng khớp"));
    }

    // =====================================================================
    // 4. NHÓM TEST REST CONTROLLER ENDPOINT (HTTP STATUS CODE)
    // =====================================================================

    @Test
    @DisplayName("TC_AUTH_API_01: POST /api/auth/login trả về 200 OK khi đăng nhập đúng")
    public void testLoginApiSuccess() {
        LoginRequest req = new LoginRequest("admin", "123");
        ResponseEntity<?> response = authController.loginApi(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertTrue(body.isSuccess());
        assertEquals("Đăng nhập thành công", body.getMessage());
    }

    @Test
    @DisplayName("TC_AUTH_API_02: POST /api/auth/login trả về 401 UNAUTHORIZED khi sai mật khẩu")
    public void testLoginApiUnauthorized() {
        LoginRequest req = new LoginRequest("admin", "SaiPass");
        ResponseEntity<?> response = authController.loginApi(req);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertFalse(body.isSuccess());
    }

    @Test
    @DisplayName("TC_AUTH_API_03: POST /api/auth/login trả về 400 BAD_REQUEST khi body null")
    public void testLoginApiBadRequest() {
        ResponseEntity<?> response = authController.loginApi(null);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("TC_AUTH_19: GET /api/auth/profile trả về 200 OK với tài khoản tồn tại")
    public void testGetProfileSuccess() {
        ResponseEntity<?> response = authController.getProfile("hoangnguyen");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        ApiResponse<?> body = (ApiResponse<?>) response.getBody();
        assertTrue(body.isSuccess());
        User u = (User) body.getData();
        assertEquals("Nguyễn Hoàng", u.getFullName());
    }

    @Test
    @DisplayName("TC_AUTH_20: GET /api/auth/profile trả về 404 NOT_FOUND với tài khoản lạ")
    public void testGetProfileNotFound() {
        ResponseEntity<?> response = authController.getProfile("user_la_chua_dang_ky");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
