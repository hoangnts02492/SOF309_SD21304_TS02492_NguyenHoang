package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.listeners.TestListener;
import com.poly.sof309.ui.pages.CartPage;
import com.poly.sof309.ui.pages.ProductPage;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - TUẦN 3 & 4] KỊCH BẢN E2E SELENIUM + TESTNG CHO MUA SẮM & ĐẶT HÀNG
 * - Phân nhóm TestNG: groups = {"smoke"} và groups = {"regression"}.
 * - Ràng buộc phụ thuộc: dependsOnMethods = {"testProductDetailAndVoucher"}.
 * =========================================================================
 */
@Listeners(TestListener.class)
public class ShopFlowTest extends BaseUiTest {

    @Test(groups = {"smoke"})
    public void testSearchAndSortProducts() {
        ProductPage productPage = new ProductPage(driver);
        productPage.openHome(baseUrl);

        // 1. Tìm kiếm sản phẩm theo từ khóa 'Logitech'
        productPage.searchProduct("Logitech");
        Assert.assertTrue(productPage.getProductCardCount() >= 1,
                "Phải tìm thấy ít nhất 1 sản phẩm Logitech");
        Assert.assertTrue(productPage.getFirstProductTitle().toLowerCase().contains("logitech"),
                "Sản phẩm đầu tiên phải chứa từ khóa Logitech");

        // 2. Làm mới trang và sắp xếp giá tăng dần
        productPage.openHome(baseUrl);
        productPage.selectSort("price-asc");
        long lowestPrice = productPage.getFirstProductPriceValue();
        Assert.assertEquals(lowestPrice, 1090000L,
                "Khi sắp xếp giá tăng dần, sản phẩm đầu tiên phải có giá 1.090.000₫");
    }

    @Test(groups = {"smoke"})
    public void testProductDetailAndVoucher() {
        ProductPage productPage = new ProductPage(driver);
        CartPage cartPage = new CartPage(driver);

        productPage.openHome(baseUrl);
        String expectedTitle = productPage.getFirstProductTitle();

        // 1. Mở Modal chi tiết sản phẩm
        productPage.openFirstProductDetail();
        Assert.assertEquals(productPage.getModalTitle(), expectedTitle);
        Assert.assertTrue(productPage.isSpecsTableVisible(),
                "Bảng thông số kỹ thuật sản phẩm phải hiển thị trong modal");

        // 2. Thêm vào giỏ hàng
        productPage.addToCartFromDetailModal();
        cartPage.waitForCartDrawerOpen();
        Assert.assertEquals(cartPage.getCartCount(), "1",
                "Badge số lượng giỏ hàng phải tăng lên 1");
        Assert.assertTrue(cartPage.getCartItemsText().contains(expectedTitle),
                "Khay giỏ hàng phải chứa tên sản phẩm vừa thêm");

        // 3. Kiểm tra voucher không hợp lệ
        cartPage.applyVoucher("VOUCHERSAI");
        Assert.assertTrue(cartPage.getVoucherMessage().contains("không hợp lệ"),
                "Mã voucher sai phải hiển thị thông báo không hợp lệ");

        // 4. Kiểm tra voucher hợp lệ GEARVIP10 (Giảm 10%)
        cartPage.applyVoucher("GEARVIP10");
        Assert.assertTrue(cartPage.isDiscountRowDisplayed(),
                "Dòng giảm giá phải hiển thị khi áp dụng GEARVIP10");
        Assert.assertTrue(cartPage.getDiscountText().startsWith("-"),
                "Số tiền giảm giá phải có dấu trừ ở đầu");
    }

    @Test(groups = {"regression"}, dependsOnMethods = {"testProductDetailAndVoucher"})
    public void testCheckoutOrderSuccess() {
        ProductPage productPage = new ProductPage(driver);
        CartPage cartPage = new CartPage(driver);

        productPage.openHome(baseUrl);
        productPage.openFirstProductDetail();
        productPage.addToCartFromDetailModal();

        cartPage.applyVoucher("GEARVIP10");
        cartPage.proceedToCheckout();
        cartPage.submitOrder(
                "Nguyễn Hoàng",
                "0987654321",
                "hoang.ts02492@poly.edu.vn",
                "123 Cầu Giấy, Hà Nội",
                "Giao giờ hành chính"
        );

        Assert.assertTrue(cartPage.isOrderSuccessDisplayed(),
                "Modal thông báo đặt hàng thành công phải hiển thị");
        Assert.assertTrue(cartPage.getSuccessOrderCode().startsWith("CBV-"),
                "Mã đơn hàng tạo thành công phải có định dạng CBV-xxxxxx");
        Assert.assertTrue(cartPage.getSuccessCustomerName().contains("Nguyễn Hoàng"),
                "Tên khách hàng trên modal thành công phải khớp");
    }
}

