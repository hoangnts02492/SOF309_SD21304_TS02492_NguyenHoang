package com.poly.sof309.controllers;

import com.poly.sof309.models.Customer;
import com.poly.sof309.models.Order;
import com.poly.sof309.models.OrderItem;
import com.poly.sof309.services.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * =========================================================================
 * [Y3 - TUẦN 2] UNIT TEST CHO ORDERCONTROLLER & ORDERSERVICE (JUNIT 5)
 * Kế thừa kỹ thuật:
 * - Parameterized Test (Lab 2): Quét dữ liệu biên thông tin người nhận hàng
 * - Boundary Value Analysis: Kiểm tra giỏ hàng rỗng và đủ sản phẩm
 * - Timeout Testing (Lab 3): Đảm bảo giao dịch tạo đơn hàng dưới 2 giây
 * =========================================================================
 */
@Timeout(value = 2, unit = TimeUnit.SECONDS)
public class OrderControllerTest {

    private OrderService orderService;
    private OrderController orderController;

    @BeforeEach
    public void setUp() {
        orderService = new OrderService();
        orderController = new OrderController(orderService);
    }

    private Order createSampleValidOrder() {
        Customer customer = new Customer("Nguyễn Văn A", "0912345678", "123 Cầu Giấy, Hà Nội", "nva@gmail.com");
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem("cbv-01", "Logitech G Pro X Superlight 2", 3490000, 1, "image.jpg"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setItems(items);
        order.setTotal(3490000);
        order.setNote("Giao giờ hành chính");
        return order;
    }

    @Test
    @DisplayName("TC_ORDER_01: Đặt hàng thành công khi điền đầy đủ thông tin hợp lệ")
    public void testCreateOrderSuccess() {
        Order order = createSampleValidOrder();
        ResponseEntity<?> res = orderController.createOrder(order);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertNotNull(res.getBody());

        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) res.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals("Đặt hàng thành công!", body.get("message"));

        Order createdOrder = (Order) body.get("order");
        assertNotNull(createdOrder.getId());
        assertTrue(createdOrder.getId().startsWith("CBV-"));
        assertEquals("Chờ xác nhận", createdOrder.getStatus());
    }

    @Test
    @DisplayName("TC_ORDER_02: Đặt hàng thất bại khi thiếu họ tên người nhận")
    public void testCreateOrderMissingCustomerName() {
        Order order = createSampleValidOrder();
        order.getCustomer().setName("   "); // Trống tên

        ResponseEntity<?> res = orderController.createOrder(order);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> body = (Map<String, String>) res.getBody();
        assertTrue(body.get("error").contains("Vui lòng điền đầy đủ"));
    }

    @Test
    @DisplayName("TC_ORDER_03: Đặt hàng thất bại khi thiếu số điện thoại người nhận")
    public void testCreateOrderMissingCustomerPhone() {
        Order order = createSampleValidOrder();
        order.getCustomer().setPhone("");

        ResponseEntity<?> res = orderController.createOrder(order);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> body = (Map<String, String>) res.getBody();
        assertTrue(body.get("error").contains("Vui lòng điền đầy đủ"));
    }

    @Test
    @DisplayName("TC_ORDER_04: Đặt hàng thất bại khi thiếu địa chỉ giao hàng")
    public void testCreateOrderMissingCustomerAddress() {
        Order order = createSampleValidOrder();
        order.getCustomer().setAddress(null);

        ResponseEntity<?> res = orderController.createOrder(order);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @Test
    @DisplayName("TC_ORDER_05: Đặt hàng thất bại khi giỏ hàng rỗng (Biên 0 sản phẩm)")
    public void testCreateOrderEmptyItemsList() {
        Order order = createSampleValidOrder();
        order.setItems(Collections.emptyList()); // Giỏ hàng rỗng

        ResponseEntity<?> res = orderController.createOrder(order);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @ParameterizedTest(name = "TC_ORDER_PARAM_{index}: name=''{0}'', phone=''{1}'', address=''{2}'', hasItems={3} -> hợp lệ={4}")
    @CsvSource({
            "Nguyễn Hoàng, 0987654321, Hà Nội, true, true",
            "'', 0987654321, Hà Nội, true, false",
            "Nguyễn Hoàng, '', Hà Nội, true, false",
            "Nguyễn Hoàng, 0987654321, '', true, false",
            "Nguyễn Hoàng, 0987654321, Hà Nội, false, false"
    })
    @DisplayName("TC_ORDER_PARAM_01: [Parameterized] Quét ma trận kiểm thử thông tin đơn hàng")
    public void testOrderInformationParameterized(String name, String phone, String address, boolean hasItems, boolean expectedSuccess) {
        Customer c = new Customer(name, phone, address, "test@domain.com");
        Order order = new Order();
        order.setCustomer(c);
        if (hasItems) {
            order.setItems(Collections.singletonList(new OrderItem("cbv-01", "Chuột", 1000000, 1, "img.png")));
        } else {
            order.setItems(Collections.emptyList());
        }

        ResponseEntity<?> res = orderController.createOrder(order);
        if (expectedSuccess) {
            assertEquals(HttpStatus.CREATED, res.getStatusCode());
        } else {
            assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        }
    }

    @Test
    @DisplayName("TC_ORDER_06: Lấy toàn bộ danh sách đơn hàng đã tạo")
    public void testGetAllOrders() {
        Order o1 = createSampleValidOrder();
        orderController.createOrder(o1);

        ResponseEntity<List<Order>> res = orderController.getAllOrders();
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertNotNull(res.getBody());
        assertFalse(res.getBody().isEmpty());
    }

    @Test
    @DisplayName("TC_ORDER_07: Lấy chi tiết đơn hàng theo mã ID hợp lệ và không tồn tại")
    public void testGetOrderById() {
        Order o1 = createSampleValidOrder();
        ResponseEntity<?> createRes = orderController.createOrder(o1);
        @SuppressWarnings("unchecked")
        Order created = (Order) ((Map<String, Object>) createRes.getBody()).get("order");

        // Tìm theo ID đúng
        ResponseEntity<?> foundRes = orderController.getOrderById(created.getId());
        assertEquals(HttpStatus.OK, foundRes.getStatusCode());
        assertEquals(created.getId(), ((Order) foundRes.getBody()).getId());

        // Tìm theo ID sai
        ResponseEntity<?> notFoundRes = orderController.getOrderById("CBV-KHONG_CO");
        assertEquals(HttpStatus.NOT_FOUND, notFoundRes.getStatusCode());
    }
}
