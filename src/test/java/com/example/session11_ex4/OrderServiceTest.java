package com.example.session11_ex4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
    }

    @Test
    @DisplayName("Test Line Coverage 100% cho hàm tính giảm giá (Nhưng Branch Coverage thiếu)")
    void testCalculateDiscount_LineCoverageHigh() {
        double discount = orderService.calculateDiscount(200.0, true);
        assertThat(discount).isEqualTo(40.0);
    }

    @Test
    @DisplayName("Test Line Coverage cao cho hàm thanh toán (Bị lọt lỗi logic do thiếu test nhánh Catch)")
    void testProcessPayment_HappyPathOnly() throws Exception {
        OrderService.PaymentGateway paymentGateway = mock(OrderService.PaymentGateway.class);
        OrderService.OrderRepository orderRepository = mock(OrderService.OrderRepository.class);
        OrderService.Order order = new OrderService.Order(150.0);

        orderService.processPayment(order, paymentGateway, orderRepository);

        assertThat(order.getStatus()).isEqualTo("SUCCESS");
        verify(orderRepository, times(1)).save(order);
    }
}