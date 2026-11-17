package com.poly.sof309.controllers;

import com.poly.sof309.models.VoucherVerifyRequest;
import com.poly.sof309.models.VoucherVerifyResponse;
import com.poly.sof309.services.VoucherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3 - TUẦN 2] UNIT TEST CHO VOUCHERCONTROLLER & VOUCHERSERVICE (JUNIT 5)
 * Kế thừa kỹ thuật:
 * - Parameterized Test (Lab 2): Kiểm thử các mã giảm giá và tính toán chiết khấu
 * - Timeout Testing (Lab 3): Xác thực tốc độ xử lý mã giảm giá dưới 1 giây
 * =========================================================================
 */
@Timeout(value = 1, unit = TimeUnit.SECONDS)
public class VoucherControllerTest {

    private VoucherService voucherService;
    private VoucherController voucherController;

    @BeforeEach
    public void setUp() {
        voucherService = new VoucherService();
        voucherController = new VoucherController(voucherService);
    }

    @Test
    @DisplayName("TC_VOUCHER_01: Xác thực thành công mã GEARVIP10 (Giảm 10%)")
    public void testVerifyVoucherGearVip10() {
        VoucherVerifyRequest req = new VoucherVerifyRequest("GEARVIP10");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        assertTrue(res.getBody().isValid());
        assertEquals("GEARVIP10", res.getBody().getCode());
        assertEquals(10, res.getBody().getDiscountPercent());
        assertFalse(res.getBody().isFreeShipping());
    }

    @Test
    @DisplayName("TC_VOUCHER_02: Xác thực thành công mã FREESHIP (Miễn phí vận chuyển)")
    public void testVerifyVoucherFreeShip() {
        VoucherVerifyRequest req = new VoucherVerifyRequest("FREESHIP");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        assertTrue(res.getBody().isValid());
        assertTrue(res.getBody().isFreeShipping());
    }

    @Test
    @DisplayName("TC_VOUCHER_03: Xác thực thành công mã CHAOBAN (Giảm 100.000₫ tiền mặt)")
    public void testVerifyVoucherChaoBan() {
        VoucherVerifyRequest req = new VoucherVerifyRequest("CHAOBAN");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        assertTrue(res.getBody().isValid());
        assertEquals(100000, res.getBody().getDiscountAmount());
    }

    @Test
    @DisplayName("TC_VOUCHER_04: Xác thực thành công mã thành viên CONBOVUIVE (Giảm 15%)")
    public void testVerifyVoucherConBoVuiVe() {
        VoucherVerifyRequest req = new VoucherVerifyRequest("CONBOVUIVE");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(req);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        assertTrue(res.getBody().isValid());
        assertEquals(15, res.getBody().getDiscountPercent());
    }

    @Test
    @DisplayName("TC_VOUCHER_05: Xác thực không phân biệt chữ hoa chữ thường của mã voucher")
    public void testVerifyVoucherCaseInsensitive() {
        VoucherVerifyRequest reqLower = new VoucherVerifyRequest("gearvip10");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(reqLower);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertTrue(res.getBody().isValid());
        assertEquals("GEARVIP10", res.getBody().getCode());
    }

    @Test
    @DisplayName("TC_VOUCHER_06: Xác thực thất bại trả về 404 khi nhập mã không tồn tại")
    public void testVerifyVoucherInvalidCode() {
        VoucherVerifyRequest req = new VoucherVerifyRequest("DISCOUNT999");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(req);

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertNotNull(res.getBody());
        assertFalse(res.getBody().isValid());
        assertTrue(res.getBody().getMessage().contains("không hợp lệ hoặc đã hết hạn"));
    }

    @Test
    @DisplayName("TC_VOUCHER_07: Xác thực thất bại trả về 400 khi để trống mã voucher")
    public void testVerifyVoucherEmptyCode() {
        VoucherVerifyRequest reqEmpty = new VoucherVerifyRequest("");
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(reqEmpty);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertFalse(res.getBody().isValid());
        assertTrue(res.getBody().getMessage().contains("Vui lòng nhập mã"));
    }

    @ParameterizedTest(name = "TC_VOUCHER_PARAM_{index}: code=''{0}'' -> hợp lệ={1}, giảm %={2}, giảm tiền={3}, freeship={4}")
    @CsvSource({
            "GEARVIP10, true, 10, 0, false",
            "FREESHIP, true, 0, 0, true",
            "CHAOBAN, true, 0, 100000, false",
            "CONBOVUIVE, true, 15, 0, false",
            "freeship, true, 0, 0, true",
            "gearvip10, true, 10, 0, false",
            "MA_KHONG_TON_TAI, false, 0, 0, false",
            "EXPIRED123, false, 0, 0, false"
    })
    @DisplayName("TC_VOUCHER_PARAM_01: [Parameterized] Quét danh mục các mã coupon ưu đãi")
    public void testVouchersParameterized(String code, boolean expectedValid, int expectedPercent, long expectedAmount, boolean expectedFreeShip) {
        VoucherVerifyRequest req = new VoucherVerifyRequest(code);
        ResponseEntity<VoucherVerifyResponse> res = voucherController.verifyVoucher(req);

        if (expectedValid) {
            assertEquals(HttpStatus.OK, res.getStatusCode());
            assertTrue(res.getBody().isValid());
            assertEquals(expectedPercent, res.getBody().getDiscountPercent());
            assertEquals(expectedAmount, res.getBody().getDiscountAmount());
            assertEquals(expectedFreeShip, res.getBody().isFreeShipping());
        } else {
            assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
            assertFalse(res.getBody().isValid());
        }
    }
}
