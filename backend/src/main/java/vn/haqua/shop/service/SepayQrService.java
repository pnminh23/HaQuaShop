package vn.haqua.shop.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import vn.haqua.shop.config.AppProperties;
import vn.haqua.shop.dto.QrPayment;
import vn.haqua.shop.entity.Order;
import vn.haqua.shop.enums.OrderStatus;
import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.enums.PaymentStatus;

/** Dựng mã VietQR cho đơn chuyển khoản; SePay báo tiền về qua webhook. */
@Service
@RequiredArgsConstructor
public class SepayQrService {

    private final AppProperties props;

    public boolean isConfigured() {
        var s = props.sepay();
        return s.bank() != null && !s.bank().isBlank() && s.accountNumber() != null && !s.accountNumber().isBlank();
    }

    /** Nội dung chuyển khoản: mã đơn bỏ gạch (ngân hàng hay bỏ ký tự đặc biệt). */
    public static String transferContent(String orderCode) {
        return orderCode.replace("-", "");
    }

    /** Mã QR để hiện lại cho đơn còn chờ chuyển khoản; null nếu không còn trả được. */
    public QrPayment pendingFor(Order o) {
        if (!isConfigured() || o.getPaymentMethod() != PaymentMethod.QR || o.getPaymentStatus() != PaymentStatus.UNPAID
                || o.getStatus() != OrderStatus.PENDING) {
            return null;
        }
        QrPayment qr = forOrder(o);
        return qr.expiresAt().isAfter(Instant.now()) ? qr : null;
    }

    public QrPayment forOrder(Order o) {
        var s = props.sepay();
        String content = transferContent(o.getCode());
        String url = UriComponentsBuilder.fromUriString("https://vietqr.app/img")
                .queryParam("acc", "{acc}").queryParam("bank", "{bank}")
                .queryParam("amount", "{amount}").queryParam("des", "{des}")
                .encode(StandardCharsets.UTF_8)
                .buildAndExpand(s.accountNumber(), s.bank(), o.getTotal(), content)
                .toUriString();
        return new QrPayment(url, s.bank(), s.accountNumber(), s.accountName(), o.getTotal(), content,
                o.getCreatedAt().plus(props.shop().qrExpireMinutes(), ChronoUnit.MINUTES), s.testMode());
    }
}
