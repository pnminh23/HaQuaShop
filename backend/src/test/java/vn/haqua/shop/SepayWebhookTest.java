package vn.haqua.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import java.util.concurrent.atomic.AtomicLong;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import vn.haqua.shop.dto.OrderDtos.CheckoutResponse;
import vn.haqua.shop.entity.Order;
import vn.haqua.shop.enums.OrderStatus;
import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.enums.PaymentStatus;
import vn.haqua.shop.enums.PaymentTxnStatus;
import vn.haqua.shop.enums.SepayOutcome;
import vn.haqua.shop.repository.PaymentRepository;
import vn.haqua.shop.repository.SepayTransactionRepository;

@AutoConfigureMockMvc
class SepayWebhookTest extends SepayTestSupport {

    private static final AtomicLong IDS = new AtomicLong(1000);

    @Autowired MockMvc mvc;
    @Autowired SepayTransactionRepository transactions;
    @Autowired PaymentRepository payments;
    @Autowired TransactionTemplate tx;

    private static String json(long id, String account, String code, String text, String type, long amount) {
        return """
                {"id":%d,"gateway":"MBBank","transactionDate":"2026-12-04 10:00:00","accountNumber":"%s",\
                "subAccount":"","code":%s,"content":"%s","transferType":"%s","description":"",\
                "transferAmount":%d,"accumulated":0,"referenceCode":"FT1"}"""
                .formatted(id, account, code == null ? "null" : "\"" + code + "\"", text, type, amount);
    }

    private ResultActions send(String body, String secret) throws Exception {
        String ts = String.valueOf(Instant.now().getEpochSecond());
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String sig = HexFormat.of().formatHex(mac.doFinal((ts + "." + body).getBytes(StandardCharsets.UTF_8)));
        return mvc.perform(post("/api/payments/sepay/webhook").contentType("application/json")
                .header("X-SePay-Signature", "sha256=" + sig).header("X-SePay-Timestamp", ts)
                .content(body.getBytes(StandardCharsets.UTF_8)));
    }

    private long pay(CheckoutResponse order, long amount) throws Exception {
        long id = IDS.incrementAndGet();
        send(json(id, "0123456789", order.qr().content(), order.qr().content(), "in", amount), "test-secret")
                .andExpect(status().isOk()).andExpect(content().json("{\"success\":true}"));
        return id;
    }

    private Order reload(CheckoutResponse res) {
        return orderRepository.findByCode(res.orderCode()).orElseThrow();
    }

    private SepayOutcome outcome(long sepayId) {
        return transactions.findBySepayId(sepayId).orElseThrow().getOutcome();
    }

    private long confirmations(CheckoutResponse res) {
        return tx.execute(s -> reload(res).getHistory().stream()
                .filter(h -> "CONFIRMED".equals(h.getToStatus())).count());
    }

    private void assertPaid(CheckoutResponse res) {
        assertThat(reload(res).getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(reload(res).getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    private void assertWaiting(CheckoutResponse res, OrderStatus expected) {
        assertThat(reload(res).getPaymentStatus()).isEqualTo(PaymentStatus.UNPAID);
        assertThat(reload(res).getStatus()).isEqualTo(expected);
    }

    @Test
    void exactAmountMarksPaidAndConfirmed() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        long id = pay(res, res.total());

        assertPaid(res);
        Long orderId = reload(res).getId();
        assertThat(payments.findFirstByOrderIdAndStatus(orderId, PaymentTxnStatus.SUCCESS)).isPresent();
        assertThat(outcome(id)).isEqualTo(SepayOutcome.MATCHED);
    }

    @Test
    void overpaymentIsAccepted() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        assertThat(outcome(pay(res, res.total() + 1000))).isEqualTo(SepayOutcome.MATCHED);
        assertPaid(res);
    }

    @Test
    void replayIsIgnored() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        long id = IDS.incrementAndGet();
        String body = json(id, "0123456789", res.qr().content(), "x", "in", res.total());
        long before = transactions.count();

        send(body, "test-secret").andExpect(status().isOk());
        send(body, "test-secret").andExpect(status().isOk()).andExpect(content().json("{\"success\":true}"));

        assertThat(transactions.count()).isEqualTo(before + 1);
        assertThat(confirmations(res)).isEqualTo(1);
    }

    @Test
    void secondTransferIsDuplicate() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        pay(res, res.total());
        assertThat(outcome(pay(res, res.total()))).isEqualTo(SepayOutcome.DUPLICATE);
        assertThat(confirmations(res)).isEqualTo(1);
    }

    @Test
    void findsCodeInNoisyLowercaseContent() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        long id = IDS.incrementAndGet();
        send(json(id, "0123456789", null, "ck " + res.qr().content().toLowerCase() + " FT123", "in", res.total()),
                "test-secret").andExpect(status().isOk());

        assertThat(outcome(id)).isEqualTo(SepayOutcome.MATCHED);
        assertPaid(res);
    }

    @Test
    void findsCodeTypedWithSeparators() throws Exception {
        for (String separator : new String[] {"-", " "}) {
            var res = placeOrder(PaymentMethod.QR);
            long id = IDS.incrementAndGet();
            send(json(id, "0123456789", null, "tt " + res.orderCode().replace("-", separator), "in", res.total()),
                    "test-secret").andExpect(status().isOk());

            assertThat(outcome(id)).as("separator '%s'", separator).isEqualTo(SepayOutcome.MATCHED);
        }
    }

    @Test
    void underpaidStaysPending() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        assertThat(outcome(pay(res, res.total() - 1))).isEqualTo(SepayOutcome.UNDERPAID);
        assertWaiting(res, OrderStatus.PENDING);
    }

    @Test
    void lateTransferKeepsOrderCancelled() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        orderService.cancelByCustomer(res.orderCode(), PHONE, null);

        assertThat(outcome(pay(res, res.total()))).isEqualTo(SepayOutcome.LATE);
        assertWaiting(res, OrderStatus.CANCELLED);
    }

    @Test
    void wrongAccountOrOutgoingIsIgnored() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        long wrong = IDS.incrementAndGet();
        long out = IDS.incrementAndGet();
        send(json(wrong, "999", res.qr().content(), "x", "in", res.total()), "test-secret").andExpect(status().isOk());
        send(json(out, "0123456789", res.qr().content(), "x", "out", res.total()), "test-secret").andExpect(status().isOk());

        assertThat(outcome(wrong)).isEqualTo(SepayOutcome.IGNORED);
        assertThat(outcome(out)).isEqualTo(SepayOutcome.IGNORED);
        assertWaiting(res, OrderStatus.PENDING);
    }

    @Test
    void unknownCodeOrNonQrOrderIsUnmatched() throws Exception {
        long unknown = IDS.incrementAndGet();
        send(json(unknown, "0123456789", null, "tien an trua", "in", 1000), "test-secret").andExpect(status().isOk());
        var cod = placeOrder(PaymentMethod.COD);
        long codId = IDS.incrementAndGet();
        send(json(codId, "0123456789", null, cod.orderCode().replace("-", ""), "in", cod.total()), "test-secret")
                .andExpect(status().isOk());

        assertThat(outcome(unknown)).isEqualTo(SepayOutcome.UNMATCHED);
        assertThat(outcome(codId)).isEqualTo(SepayOutcome.UNMATCHED);
        assertWaiting(cod, OrderStatus.PENDING);
    }

    @Test
    void badSignatureIsRejected() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        long before = transactions.count();

        send(json(IDS.incrementAndGet(), "0123456789", res.qr().content(), "x", "in", res.total()), "wrong")
                .andExpect(status().isUnauthorized());

        assertThat(transactions.count()).isEqualTo(before);
        assertWaiting(res, OrderStatus.PENDING);
    }
}
