package vn.haqua.shop.service;

import java.time.Instant;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.haqua.shop.config.AppProperties;
import vn.haqua.shop.dto.SepayWebhook;
import vn.haqua.shop.entity.Order;
import vn.haqua.shop.entity.SepayTransaction;
import vn.haqua.shop.enums.OrderStatus;
import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.enums.PaymentStatus;
import vn.haqua.shop.enums.PaymentTxnStatus;
import vn.haqua.shop.enums.SepayOutcome;
import vn.haqua.shop.event.PaymentSucceededEvent;
import vn.haqua.shop.repository.OrderRepository;
import vn.haqua.shop.repository.PaymentRepository;
import vn.haqua.shop.repository.SepayTransactionRepository;

/** Đối chiếu tiền về từ SePay với đơn chuyển khoản QR. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SepayWebhookService {

    private static final Pattern ORDER_CODE = Pattern.compile("HQ[-\\s.]?(\\d{6})[-\\s.]?([A-Z2-9]{4})", Pattern.CASE_INSENSITIVE);

    private final SepayTransactionRepository transactions;
    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final ApplicationEventPublisher events;
    private final AppProperties props;

    /** Rỗng khi giao dịch này đã xử lý rồi (SePay gửi lại). */
    @Transactional
    public Optional<SepayOutcome> handle(SepayWebhook w) {
        if (transactions.existsBySepayId(w.id())) {
            return Optional.empty();
        }
        boolean incoming = "in".equalsIgnoreCase(w.transferType())
                && props.sepay().accountNumber().equals(w.accountNumber());
        Order order = incoming ? findOrder(w).orElse(null) : null;
        SepayOutcome outcome = !incoming ? SepayOutcome.IGNORED : classify(order, w.transferAmount());

        SepayTransaction t = new SepayTransaction();
        t.setSepayId(w.id());
        t.setGateway(w.gateway());
        t.setAccountNumber(w.accountNumber());
        t.setAmount(w.transferAmount());
        t.setContent(w.content() == null || w.content().length() <= 1000 ? w.content() : w.content().substring(0, 1000));
        t.setReferenceCode(w.referenceCode());
        t.setOrder(order);
        t.setOutcome(outcome);
        transactions.save(t);

        if (outcome == SepayOutcome.MATCHED) {
            payments.findFirstByOrderIdAndStatus(order.getId(), PaymentTxnStatus.PENDING).ifPresent(p -> {
                p.setStatus(PaymentTxnStatus.SUCCESS);
                p.setPaidAt(Instant.now());
            });
            events.publishEvent(new PaymentSucceededEvent(order.getId(), "SePay " + w.id()));
        } else if (outcome != SepayOutcome.IGNORED) {
            log.warn("Giao dịch SePay {} cần kiểm tra: {}, số tiền {}, đơn {}", w.id(), outcome, w.transferAmount(),
                    order == null ? "(không rõ)" : order.getCode());
        }
        return Optional.of(outcome);
    }

    private SepayOutcome classify(Order order, long amount) {
        if (order == null || order.getPaymentMethod() != PaymentMethod.QR) {
            return SepayOutcome.UNMATCHED;
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return SepayOutcome.LATE;
        }
        if (order.getPaymentStatus() != PaymentStatus.UNPAID) {
            return SepayOutcome.DUPLICATE;
        }
        return amount < order.getTotal() ? SepayOutcome.UNDERPAID : SepayOutcome.MATCHED;
    }

    /** Ưu tiên trường code SePay tách sẵn, không được thì tìm trong nội dung chuyển khoản. */
    private Optional<Order> findOrder(SepayWebhook w) {
        for (String text : new String[] {w.code(), w.content()}) {
            if (text == null) {
                continue;
            }
            Matcher m = ORDER_CODE.matcher(text);
            while (m.find()) {
                Optional<Order> order = orders.findByCode("HQ-" + m.group(1) + "-" + m.group(2).toUpperCase());
                if (order.isPresent()) {
                    return order;
                }
            }
        }
        return Optional.empty();
    }
}
