package vn.haqua.shop.service;

import org.springframework.web.util.HtmlUtils;

import vn.haqua.shop.event.OrderMailEvent;

/**
 * Soạn email đơn hàng: bố cục bảng + style inline để hiển thị đúng trên Gmail/Outlook/điện thoại.
 * Mọi chuỗi do khách nhập đều được escape.
 */
final class OrderMailTemplate {

    record Content(String subject, String html, String text) {
    }

    private static final String BRAND = "#2c4231";
    private static final String BRAND_SOFT = "#eef3ec";
    private static final String INK = "#1f2a1c";
    private static final String MUTED = "#6b7568";
    private static final String LINE = "#e6e9e1";

    private OrderMailTemplate() {
    }

    /** Màu + chữ của huy hiệu trạng thái và lời mở đầu, theo loại email. */
    private record Look(String subject, String badge, String badgeBg, String badgeFg, String headline, String intro) {
    }

    private static Look look(OrderMailEvent e, String shopName) {
        return switch (e.kind()) {
            case PLACED -> new Look("[" + shopName + "] Đã nhận đơn hàng " + e.orderCode(), "Đã đặt hàng", "#e3eefb",
                    "#1f5fa8", "Cảm ơn bạn đã đặt hàng!",
                    "Chúng tôi đã ghi nhận đơn hàng của bạn và sẽ sớm xác nhận để giao hàng."
                            + (e.paymentMethodLabel().startsWith("Chuyển khoản") && !e.paid()
                            ? " Vui lòng hoàn tất chuyển khoản trước khi mã QR hết hạn để đơn được giữ."
                            : ""));
            case PAID -> new Look("[" + shopName + "] Đã nhận thanh toán đơn " + e.orderCode(), "Đã thanh toán",
                    "#dff3e4", "#1d7a3a", "Chúng tôi đã nhận được thanh toán",
                    "Cảm ơn bạn! Đơn hàng đã được xác nhận và sẽ sớm được chuẩn bị để giao.");
            case CANCELLED -> new Look("[" + shopName + "] Đơn hàng " + e.orderCode() + " đã được hủy", "Đã hủy",
                    "#fbe4e1", "#b3261e", "Đơn hàng đã được hủy",
                    "Đơn hàng của bạn đã được hủy."
                            + (e.reason() == null || e.reason().isBlank() ? "" : " Lý do: " + e.reason() + ".")
                            + (e.refundPending()
                            ? " Khoản bạn đã thanh toán sẽ được hoàn lại, nhân viên sẽ liên hệ với bạn."
                            : ""));
        };
    }

    static Content build(OrderMailEvent e, String shopName, String siteUrl) {
        Look l = look(e, shopName);
        String link = siteUrl == null || siteUrl.isBlank() ? null
                : siteUrl.replaceAll("/+$", "") + "/tra-cuu-don-hang?code=" + esc(e.orderCode());

        StringBuilder items = new StringBuilder();
        for (OrderMailEvent.Line li : e.lines()) {
            items.append("<tr><td style=\"padding:12px 0;border-bottom:1px solid ").append(LINE).append(";font-size:14px\">")
                    .append("<div style=\"font-weight:600;color:").append(INK).append("\">").append(esc(li.name())).append("</div>")
                    .append("<div style=\"color:").append(MUTED).append(";font-size:13px;margin-top:2px\">")
                    .append(li.variant() == null || li.variant().isBlank() ? "" : esc(li.variant()) + " · ")
                    .append("Số lượng ").append(li.qty()).append("</div></td>")
                    .append("<td align=\"right\" style=\"padding:12px 0;border-bottom:1px solid ").append(LINE)
                    .append(";font-size:14px;font-weight:600;color:").append(INK).append(";white-space:nowrap\">")
                    .append(vnd(li.lineTotal())).append("</td></tr>");
        }

        String button = link == null ? "" : "<tr><td align=\"center\" style=\"padding:8px 32px 32px\">"
                + "<a href=\"" + link + "\" style=\"display:inline-block;background:" + BRAND
                + ";color:#ffffff;text-decoration:none;font-weight:600;font-size:15px;padding:13px 30px;border-radius:10px\">"
                + "Xem đơn hàng</a></td></tr>";

        String html = "<!DOCTYPE html><html lang=\"vi\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>" + esc(l.subject()) + "</title></head>"
                + "<body style=\"margin:0;padding:0;background:#f3f5f0\">"
                // dòng xem trước hiện cạnh tiêu đề trong hộp thư
                + "<div style=\"display:none;max-height:0;overflow:hidden;opacity:0\">" + esc(l.headline()) + " · Đơn "
                + esc(e.orderCode()) + " · " + vnd(e.total()) + "</div>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:#f3f5f0;padding:28px 12px\"><tr><td align=\"center\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"max-width:600px;background:#ffffff;border-radius:16px;overflow:hidden;font-family:'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:" + INK + "\">"
                // dải đầu: tên shop
                + "<tr><td style=\"background:" + BRAND + ";padding:22px 32px\"><span style=\"color:#ffffff;font-size:22px;font-weight:700;letter-spacing:.5px\">"
                + esc(shopName) + "</span><span style=\"color:#b9cbb6;font-size:13px;float:right;line-height:30px\">Laptop · Điện thoại · Tai nghe</span></td></tr>"
                // tiêu đề + huy hiệu
                + "<tr><td style=\"padding:32px 32px 8px\">"
                + "<span style=\"display:inline-block;background:" + l.badgeBg() + ";color:" + l.badgeFg()
                + ";font-size:12px;font-weight:700;padding:5px 12px;border-radius:999px;letter-spacing:.3px\">" + esc(l.badge().toUpperCase()) + "</span>"
                + "<h1 style=\"margin:14px 0 8px;font-size:24px;line-height:1.3;color:" + INK + "\">" + esc(l.headline()) + "</h1>"
                + "<p style=\"margin:0;font-size:15px;line-height:1.6;color:#44503f\">Xin chào <strong>" + esc(e.receiverName()) + "</strong>,<br>"
                + esc(l.intro()) + "</p></td></tr>"
                // mã đơn
                + "<tr><td style=\"padding:20px 32px 4px\"><table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background:" + BRAND_SOFT + ";border-radius:12px\"><tr>"
                + "<td style=\"padding:14px 18px;font-size:13px;color:" + MUTED + "\">Mã đơn hàng<div style=\"font-size:18px;font-weight:700;color:" + BRAND + ";letter-spacing:.5px;margin-top:2px\">" + esc(e.orderCode()) + "</div></td>"
                + "<td align=\"right\" style=\"padding:14px 18px;font-size:13px;color:" + MUTED + "\">Tổng thanh toán<div style=\"font-size:18px;font-weight:700;color:" + INK + ";margin-top:2px\">" + vnd(e.total()) + "</div></td>"
                + "</tr></table></td></tr>"
                // sản phẩm
                + "<tr><td style=\"padding:20px 32px 0\"><div style=\"font-size:13px;font-weight:700;color:" + MUTED + ";text-transform:uppercase;letter-spacing:.6px;margin-bottom:4px\">Sản phẩm</div>"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\">" + items + "</table></td></tr>"
                // tổng tiền
                + "<tr><td style=\"padding:14px 32px 0\"><table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"font-size:14px\">"
                + money("Tạm tính", vnd(e.subtotal()), false)
                + (e.discount() > 0 ? money("Giảm giá", "-" + vnd(e.discount()), false) : "")
                + money("Phí vận chuyển", e.shippingFee() == 0 ? "Miễn phí" : vnd(e.shippingFee()), false)
                + "<tr><td colspan=\"2\" style=\"border-top:1px solid " + LINE + ";padding-top:4px\"></td></tr>"
                + money("Tổng cộng", vnd(e.total()), true) + "</table></td></tr>"
                // thanh toán + giao hàng
                + "<tr><td style=\"padding:22px 32px 8px\"><table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\"><tr>"
                + info("Thanh toán", esc(e.paymentMethodLabel()) + "<br>" + (e.kind() == OrderMailEvent.Kind.CANCELLED
                        ? (e.refundPending() ? "Chờ hoàn tiền" : "") : (e.paid() ? "Đã thanh toán" : "Chưa thanh toán")))
                + info("Giao tới", esc(e.receiverName()) + "<br>" + esc(e.shippingAddress()))
                + "</tr></table></td></tr>"
                + button
                // chân trang
                + "<tr><td style=\"background:#f8f9f6;padding:20px 32px;font-size:12px;line-height:1.6;color:" + MUTED + ";border-top:1px solid " + LINE + "\">"
                + "Đây là email tự động từ " + esc(shopName) + ", vui lòng không trả lời trực tiếp.<br>"
                + "Cần hỗ trợ? Hãy dùng khung chat trên website để được tư vấn.</td></tr>"
                + "</table></td></tr></table></body></html>";

        return new Content(l.subject(), html, text(e, l, link));
    }

    private static String money(String label, String value, boolean strong) {
        String style = strong ? "font-size:17px;font-weight:700;color:" + INK : "color:" + MUTED;
        String valueStyle = strong ? style : "color:" + INK;
        return "<tr><td style=\"padding:5px 0;" + style + "\">" + label + "</td><td align=\"right\" style=\"padding:5px 0;"
                + valueStyle + "\">" + value + "</td></tr>";
    }

    private static String info(String title, String body) {
        return "<td valign=\"top\" width=\"50%\" style=\"padding:0 8px 16px 0;font-size:14px;line-height:1.55\">"
                + "<div style=\"font-size:13px;font-weight:700;color:" + MUTED + ";text-transform:uppercase;letter-spacing:.6px;margin-bottom:4px\">"
                + title + "</div><div style=\"color:" + INK + "\">" + body + "</div></td>";
    }

    /** Bản chữ thuần cho email client không hiển thị HTML. */
    private static String text(OrderMailEvent e, Look l, String link) {
        StringBuilder t = new StringBuilder(l.headline()).append("\n\nXin chào ").append(e.receiverName()).append(",\n")
                .append(l.intro()).append("\n\nMã đơn: ").append(e.orderCode()).append('\n');
        e.lines().forEach(li -> t.append("- ").append(li.name()).append(" × ").append(li.qty()).append(": ")
                .append(vnd(li.lineTotal())).append('\n'));
        t.append("Tổng cộng: ").append(vnd(e.total())).append("\nThanh toán: ").append(e.paymentMethodLabel())
                .append("\nGiao tới: ").append(e.shippingAddress()).append('\n');
        if (link != null) {
            t.append("\nXem đơn hàng: ").append(link.replace("&amp;", "&")).append('\n');
        }
        return t.toString();
    }

    static String vnd(long v) {
        return String.format("%,d", v).replace(',', '.') + "₫";
    }

    private static String esc(String s) {
        return s == null ? "" : HtmlUtils.htmlEscape(s, "UTF-8");
    }
}
