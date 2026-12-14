package vn.haqua.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import vn.haqua.shop.dto.OrderDtos.CheckoutResponse;
import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.event.PaymentSucceededEvent;

/** Đặt hàng, thanh toán, hủy đơn đều gửi mail tới email trên đơn (SMTP được giả lập). */
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:mail;DB_CLOSE_DELAY=-1")
class OrderEmailTest extends SepayTestSupport {

    @MockitoBean JavaMailSender sender;

    private MimeMessage newMessage() {
        return new MimeMessage((Session) null);
    }

    private String subjectOfLast(int times) throws Exception {
        ArgumentCaptor<MimeMessage> cap = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender, timeout(5000).times(times)).send(cap.capture());
        return cap.getAllValues().get(times - 1).getSubject();
    }

    @Test
    void sendsMailOnPlaceThenPaid() throws Exception {
        when(sender.createMimeMessage()).thenAnswer(i -> newMessage());

        CheckoutResponse res = placeOrder(PaymentMethod.QR, "khach@example.com");
        assertThat(subjectOfLast(1)).contains("Đã nhận đơn hàng").contains(res.orderCode());

        Long id = orderRepository.findByCode(res.orderCode()).orElseThrow().getId();
        orderService.onPaymentSucceeded(new PaymentSucceededEvent(id, "SePay 1"));
        assertThat(subjectOfLast(2)).contains("Đã nhận thanh toán").contains(res.orderCode());
    }

    @Test
    void sendsMailOnCancel() throws Exception {
        when(sender.createMimeMessage()).thenAnswer(i -> newMessage());

        CheckoutResponse res = placeOrder(PaymentMethod.COD, "khach2@example.com");
        orderService.cancelByCustomer(res.orderCode(), PHONE, null);

        ArgumentCaptor<MimeMessage> cap = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender, timeout(5000).atLeast(2)).send(cap.capture());
        assertThat(cap.getAllValues()).anyMatch(m -> {
            try {
                return m.getSubject().contains("đã được hủy") && m.getSubject().contains(res.orderCode());
            } catch (Exception e) {
                return false;
            }
        });
    }

    @Test
    void orderWithoutEmailSendsNothing() throws Exception {
        placeOrder(PaymentMethod.COD, null);
        Thread.sleep(500);
        verify(sender, org.mockito.Mockito.never()).send(any(MimeMessage.class));
    }
}
