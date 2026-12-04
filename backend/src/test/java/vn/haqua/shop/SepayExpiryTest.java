package vn.haqua.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import vn.haqua.shop.dto.OrderDtos.CheckoutResponse;
import vn.haqua.shop.enums.OrderStatus;
import vn.haqua.shop.enums.PaymentMethod;

class SepayExpiryTest extends SepayTestSupport {

    @Autowired JdbcTemplate jdbc;

    private OrderStatus statusAfterExpiryJob(int minutesOld) {
        CheckoutResponse res = placeOrder(PaymentMethod.QR);
        jdbc.update("update orders set created_at = ? where code = ?",
                Timestamp.from(Instant.now().minus(Duration.ofMinutes(minutesOld))), res.orderCode());
        orderService.cancelExpiredQrOrders();
        return orderRepository.findByCode(res.orderCode()).orElseThrow().getStatus();
    }

    /** Khách trả sát giờ: ngân hàng và SePay báo trễ vài phút thì đơn vẫn còn. */
    @Test
    void orderSurvivesTheGracePeriodAfterTheQrExpires() {
        assertThat(statusAfterExpiryJob(35)).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void orderIsCancelledAfterTheGracePeriod() {
        assertThat(statusAfterExpiryJob(41)).isEqualTo(OrderStatus.CANCELLED);
    }
}
