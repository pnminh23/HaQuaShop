package vn.haqua.shop.service;

import java.util.UUID;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.haqua.shop.client.PaymentGatewayClient;
import vn.haqua.shop.dto.PaymentInit;
import vn.haqua.shop.entity.Order;
import vn.haqua.shop.entity.Payment;
import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.repository.PaymentRepository;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository payments;
    private final PaymentGatewayClient gateway;
    private final SepayQrService sepayQr;

    /** Tạo giao dịch cho đơn thanh toán online. Gọi trong cùng transaction đặt hàng. */
    @Transactional
    public PaymentInit createPayment(Order order, int installmentMonths) {
        if (!order.getPaymentMethod().isOnline()) {
            return PaymentInit.none();
        }
        String txn = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        Payment p = new Payment(order, order.getPaymentMethod(), order.getTotal(), installmentMonths);
        p.setProviderTxnId(txn);
        payments.save(p);
        if (order.getPaymentMethod() == PaymentMethod.QR) {
            return new PaymentInit(sepayQr.forOrder(order), null);
        }
        return new PaymentInit(null, gateway.createCardSession(order, txn));
    }

}
