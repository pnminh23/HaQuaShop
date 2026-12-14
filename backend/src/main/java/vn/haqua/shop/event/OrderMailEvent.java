package vn.haqua.shop.event;

import java.util.List;

/**
 * Ảnh chụp đơn hàng tại thời điểm xảy ra sự kiện, đủ để viết email mà không cần mở lại DB
 * (listener chạy sau khi giao dịch đã commit, ngoài phiên Hibernate).
 */
public record OrderMailEvent(Kind kind, String orderCode, String toEmail, String receiverName, String shippingAddress,
                             String paymentMethodLabel, boolean paid, boolean refundPending, String reason,
                             long subtotal, long discount, long shippingFee, long total, List<Line> lines) {

    public enum Kind { PLACED, PAID, CANCELLED }

    public record Line(String name, String variant, int qty, long lineTotal) {
    }
}
