package com.poly.sof309.controllers;

import com.poly.sof309.models.ApiResponse;
import com.poly.sof309.models.Product;
import com.poly.sof309.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3 - TUẦN 2] UNIT TEST CHO PRODUCTCONTROLLER & PRODUCTSERVICE (JUNIT 5)
 * Kế thừa kỹ thuật:
 * - Parameterized Test (Lab 2): Quét giá trị biên giá bán và tồn kho
 * - Exception Testing (Lab 3): assertThrows bắt lỗi dữ liệu âm, trùng tên
 * - Timeout Testing (Lab 3): Kiểm tra thuật toán tìm kiếm và lọc không bị treo
 * =========================================================================
 */
@Timeout(value = 2, unit = TimeUnit.SECONDS)
public class ProductControllerTest {

    private ProductService productService;
    private ProductController productController;

    @BeforeEach
    public void setUp() {
        productService = new ProductService();
        productController = new ProductController(productService);
    }

    // =====================================================================
    // 1. NHÓM TEST TRA CỨU, BỘ LỌC VÀ TÌM KIẾM SẢN PHẨM (QUERY & FILTER)
    // =====================================================================

    @Test
    @DisplayName("TC_PROD_01: Tải toàn bộ danh sách sản phẩm mặc định")
    public void testGetAllProducts() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, null, null, null, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        int total = (int) response.getBody().get("total");
        assertTrue(total >= 18, "Số lượng sản phẩm mặc định phải có ít nhất 18 sản phẩm");
    }

    @Test
    @DisplayName("TC_PROD_02: Lọc sản phẩm theo danh mục Chuột Gaming (mouse)")
    public void testFilterCategoryMouse() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts("mouse", null, null, null, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        assertFalse(list.isEmpty());
        for (Product p : list) {
            assertEquals("mouse", p.getCategory().toLowerCase());
        }
    }

    @Test
    @DisplayName("TC_PROD_03: Lọc sản phẩm theo danh mục Bàn Phím Cơ (keyboard)")
    public void testFilterCategoryKeyboard() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts("keyboard", null, null, null, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        assertFalse(list.isEmpty());
        for (Product p : list) {
            assertEquals("keyboard", p.getCategory().toLowerCase());
        }
    }

    @Test
    @DisplayName("TC_PROD_04: Lọc sản phẩm theo thương hiệu Logitech")
    public void testFilterBrandLogitech() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, "Logitech", null, null, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        assertFalse(list.isEmpty());
        for (Product p : list) {
            assertEquals("Logitech", p.getBrand());
        }
    }

    @Test
    @DisplayName("TC_PROD_05: Tìm kiếm sản phẩm theo từ khóa chính xác 'Wooting'")
    public void testSearchKeywordFound() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, null, "Wooting", null, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        assertFalse(list.isEmpty());
        assertTrue(list.get(0).getName().contains("Wooting"));
    }

    @Test
    @DisplayName("TC_PROD_06: Tìm kiếm sản phẩm với từ khóa không tồn tại trả về rỗng")
    public void testSearchKeywordNotFound() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, null, "TuKhoaKhongCoTrongKho999", null, null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        int total = (int) response.getBody().get("total");
        assertEquals(0, total, "Tìm kiếm từ khóa không có phải trả về 0 kết quả");
    }

    @Test
    @DisplayName("TC_PROD_07: Lọc sản phẩm theo khoảng giá từ 1 triệu đến 5 triệu")
    public void testFilterPriceRange() {
        long min = 1000000;
        long max = 5000000;
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, null, null, null, min, max);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        for (Product p : list) {
            assertTrue(p.getPrice() >= min && p.getPrice() <= max,
                    "Giá sản phẩm " + p.getName() + " nằm ngoài khoảng quy định");
        }
    }

    @Test
    @DisplayName("TC_PROD_08: Sắp xếp danh sách sản phẩm theo giá tăng dần (price-asc)")
    public void testSortPriceAscending() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, null, null, "price-asc", null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        for (int i = 0; i < list.size() - 1; i++) {
            assertTrue(list.get(i).getPrice() <= list.get(i + 1).getPrice(),
                    "Thứ tự giá không tăng dần tại vị trí index " + i);
        }
    }

    @Test
    @DisplayName("TC_PROD_09: Sắp xếp danh sách sản phẩm theo giá giảm dần (price-desc)")
    public void testSortPriceDescending() {
        ResponseEntity<Map<String, Object>> response = productController.getProducts(null, null, null, "price-desc", null, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) response.getBody().get("data");
        for (int i = 0; i < list.size() - 1; i++) {
            assertTrue(list.get(i).getPrice() >= list.get(i + 1).getPrice(),
                    "Thứ tự giá không giảm dần tại vị trí index " + i);
        }
    }

    @Test
    @DisplayName("TC_PROD_10: Lấy chi tiết sản phẩm theo mã ID có sẵn 'cbv-01'")
    public void testGetProductByIdSuccess() {
        ResponseEntity<?> response = productController.getProductById("cbv-01");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Product p = (Product) response.getBody();
        assertNotNull(p);
        assertEquals("cbv-01", p.getId());
        assertEquals("Logitech G Pro X Superlight 2", p.getName());
    }

    @Test
    @DisplayName("TC_PROD_11: Lấy chi tiết sản phẩm với mã ID không tồn tại trả về 404")
    public void testGetProductByIdNotFound() {
        ResponseEntity<?> response = productController.getProductById("cbv-99999");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // =====================================================================
    // 2. PARAMETERIZED TEST KIỂM THỬ BIÊN GIÁ BÁN & TỒN KHO (LAB 2)
    // =====================================================================

    @ParameterizedTest(name = "TC_PROD_PRICE_PARAM_{index}: price={0}, stock={1} -> hợp lệ={2}")
    @CsvSource({
            "1, 10, true",
            "1000000, 0, true",
            "50000000, 100, true",
            "0, 10, false",
            "-50000, 10, false",
            "500000, -1, false"
    })
    @DisplayName("TC_PROD_PARAM_01: [Parameterized] Quét ma trận kiểm thử biên giá và số lượng tồn kho")
    public void testProductPriceAndStockBoundariesParameterized(long price, int stock, boolean expectedValid) {
        Product p = new Product();
        p.setName("Sản phẩm Test Biên " + price + "_" + stock);
        p.setPrice(price);
        p.setStockCount(stock);

        if (expectedValid) {
            Product created = productService.addProduct(p);
            assertNotNull(created);
            assertEquals(price, created.getPrice());
        } else {
            assertThrows(IllegalArgumentException.class, () -> productService.addProduct(p));
        }
    }

    // =====================================================================
    // 3. EXCEPTION TESTING: THÊM MỚI, SỬA, XÓA SẢN PHẨM (LAB 3)
    // =====================================================================

    @Test
    @DisplayName("TC_PROD_12: Thêm mới một sản phẩm hợp lệ vào kho hàng")
    public void testAddProductSuccess() {
        Product p = new Product();
        p.setName("Chuột Rapoo V300 Pro");
        p.setPrice(850000);
        p.setStockCount(25);
        p.setCategory("mouse");
        p.setBrand("Rapoo");

        Product created = productService.addProduct(p);
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("Chuột Rapoo V300 Pro", created.getName());
    }

    @Test
    @DisplayName("TC_PROD_13: [Exception] Thêm mới sản phẩm thất bại do giá bán = 0")
    public void testAddProductPriceZeroThrowsException() {
        Product p = new Product();
        p.setName("Hàng Miễn Phí");
        p.setPrice(0);
        p.setStockCount(10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(p);
        });
        assertTrue(ex.getMessage().contains("lớn hơn 0"));
    }

    @Test
    @DisplayName("TC_PROD_14: [Exception] Thêm mới sản phẩm thất bại do giá bán âm (< 0)")
    public void testAddProductNegativePriceThrowsException() {
        Product p = new Product();
        p.setName("Hàng Giá Âm");
        p.setPrice(-100000);
        p.setStockCount(10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(p);
        });
        assertTrue(ex.getMessage().contains("lớn hơn 0"));
    }

    @Test
    @DisplayName("TC_PROD_15: Thêm mới sản phẩm thành công với giá bán = 1₫ (Biên dưới hợp lệ)")
    public void testAddProductPriceOneDongValid() {
        Product p = new Product();
        p.setName("Sticker Gaming 1 Dong");
        p.setPrice(1);
        p.setStockCount(5);

        Product created = productService.addProduct(p);
        assertNotNull(created);
        assertEquals(1, created.getPrice());
    }

    @Test
    @DisplayName("TC_PROD_16: [Exception] Thêm mới sản phẩm thất bại do tồn kho âm (< 0)")
    public void testAddProductNegativeStockThrowsException() {
        Product p = new Product();
        p.setName("Tồn Kho Âm");
        p.setPrice(500000);
        p.setStockCount(-5);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(p);
        });
        assertTrue(ex.getMessage().contains("không được âm"));
    }

    @Test
    @DisplayName("TC_PROD_17: Thêm mới sản phẩm thành công với tồn kho = 0 (Trạng thái hết hàng)")
    public void testAddProductStockZeroValid() {
        Product p = new Product();
        p.setName("Hàng Đặt Trước Sắp Về");
        p.setPrice(1500000);
        p.setStockCount(0);

        Product created = productService.addProduct(p);
        assertNotNull(created);
        assertEquals(0, created.getStockCount());
    }

    @Test
    @DisplayName("TC_PROD_18: [Exception] Thêm mới sản phẩm thất bại do để trống tên sản phẩm")
    public void testAddProductEmptyNameThrowsException() {
        Product p = new Product();
        p.setName("   ");
        p.setPrice(500000);
        p.setStockCount(10);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            productService.addProduct(p);
        });
        assertTrue(ex.getMessage().contains("Tên sản phẩm không được để trống"));
    }

    @Test
    @DisplayName("TC_PROD_19: [Exception] Thêm mới sản phẩm thất bại do trùng tên với hàng có sẵn")
    public void testAddProductDuplicateNameThrowsException() {
        Product p = new Product();
        p.setName("Logitech G Pro X Superlight 2"); // Đã có trong danh sách
        p.setPrice(3500000);
        p.setStockCount(10);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            productService.addProduct(p);
        });
        assertTrue(ex.getMessage().contains("đã tồn tại"));
    }

    @Test
    @DisplayName("TC_PROD_20: Cập nhật thông tin giá và tồn kho của sản phẩm có sẵn")
    public void testUpdateProductSuccess() {
        Product updateData = new Product();
        updateData.setName("Logitech G Pro X Superlight 2 (Updated)");
        updateData.setPrice(3290000);
        updateData.setStockCount(99);

        Product updated = productService.updateProduct("cbv-01", updateData);
        assertNotNull(updated);
        assertEquals(3290000, updated.getPrice());
        assertEquals(99, updated.getStockCount());
    }

    @Test
    @DisplayName("TC_PROD_21: [Exception] Cập nhật sản phẩm thất bại khi ID không tồn tại")
    public void testUpdateProductNotFoundThrowsException() {
        Product updateData = new Product();
        updateData.setPrice(2000000);

        assertThrows(NoSuchElementException.class, () -> {
            productService.updateProduct("cbv-khong-ton-tai", updateData);
        });
    }

    @Test
    @DisplayName("TC_PROD_22: Xóa sản phẩm thành công khỏi kho hàng")
    public void testDeleteProductSuccess() {
        ResponseEntity<ApiResponse<Void>> response = productController.deleteProduct("cbv-16");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());

        // Kiểm tra lại không còn tìm thấy
        Product deleted = productService.getProductById("cbv-16");
        assertNull(deleted, "Sản phẩm bị xóa không còn tồn tại trong kho");
    }

    @Test
    @DisplayName("TC_PROD_23: Xóa sản phẩm thất bại trả về 404 khi mã ID không tồn tại")
    public void testDeleteProductNotFound() {
        ResponseEntity<ApiResponse<Void>> response = productController.deleteProduct("cbv-id-ao-999");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }
}
