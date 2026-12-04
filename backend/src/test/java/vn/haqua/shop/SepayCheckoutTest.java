package vn.haqua.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import vn.haqua.shop.dto.OrderDtos.CheckoutResponse;
import vn.haqua.shop.enums.PaymentMethod;

class SepayCheckoutTest extends SepayTestSupport {

    @Test
    void qrOrderReturnsVietQr() {
        CheckoutResponse res = placeOrder(PaymentMethod.QR);

        String content = res.orderCode().replace("-", "");
        assertThat(res.qr().content()).isEqualTo(content);
        assertThat(res.qr().amount()).isEqualTo(res.total());
        assertThat(res.qr().imageUrl()).startsWith("https://vietqr.app/img?")
                .contains("acc=0123456789", "bank=MBBank", "amount=" + res.total(), "des=" + content);
        assertThat(res.qr().accountName()).isEqualTo("NGUYEN VAN A");
        assertThat(res.qr().testMode()).isTrue();
        assertThat(res.qr().expiresAt())
                .isBetween(Instant.now().plus(Duration.ofMinutes(29)), Instant.now().plus(Duration.ofMinutes(31)));
        assertThat(res.redirectUrl()).isNull();
    }

    @Test
    void codOrderHasNoQr() {
        assertThat(placeOrder(PaymentMethod.COD).qr()).isNull();
    }
}
