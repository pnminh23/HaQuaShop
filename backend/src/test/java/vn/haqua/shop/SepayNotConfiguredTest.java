package vn.haqua.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.exception.ApiException;

@TestPropertySource(properties = {"haqua.sepay.bank=", "spring.datasource.url=jdbc:h2:mem:sepay-off;DB_CLOSE_DELAY=-1"})
class SepayNotConfiguredTest extends SepayTestSupport {

    @Test
    void qrOrderIsRejectedAndNothingIsCreated() {
        long before = orderRepository.count();

        assertThatThrownBy(() -> placeOrder(PaymentMethod.QR))
                .isInstanceOfSatisfying(ApiException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT))
                .hasMessage("Chuyển khoản QR chưa được cấu hình, vui lòng chọn phương thức khác");
        assertThat(orderRepository.count()).isEqualTo(before);
    }
}
