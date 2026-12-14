package vn.haqua.shop.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import vn.haqua.shop.event.OrderMailEvent;
import vn.haqua.shop.event.OrderMailEvent.Kind;
import vn.haqua.shop.event.OrderMailEvent.Line;

class OrderMailTemplateTest {

    private static OrderMailEvent event(Kind kind, String name, String reason) {
        return new OrderMailEvent(kind, "HQ-261214-AB12", "a@b.vn", name, "1 Đường A, Hà Nội", "Chuyển khoản QR",
                kind == Kind.PAID, false, reason, 2_000_000, 100_000, 30_000, 1_930_000,
                List.of(new Line("Tai nghe X", "Đen", 2, 2_000_000)));
    }

    @Test
    void subjectsAndAmounts() {
        var placed = OrderMailTemplate.build(event(Kind.PLACED, "An", null), "HaQua", "http://localhost:4200/");
        assertThat(placed.subject()).isEqualTo("[HaQua] Đã nhận đơn hàng HQ-261214-AB12");
        assertThat(placed.html()).contains("1.930.000₫", "Tai nghe X", "-100.000₫", "ĐÃ ĐẶT HÀNG")
                .contains("http://localhost:4200/tra-cuu-don-hang?code=HQ-261214-AB12");

        assertThat(OrderMailTemplate.build(event(Kind.PAID, "An", null), "HaQua", "").subject())
                .contains("Đã nhận thanh toán");
        var cancelled = OrderMailTemplate.build(event(Kind.CANCELLED, "An", "Khách hủy đơn"), "HaQua", "");
        assertThat(cancelled.subject()).contains("đã được hủy");
        assertThat(cancelled.html()).contains("Lý do: Khách hủy đơn", "ĐÃ HỦY").doesNotContain("Xem đơn hàng");
    }

    @Test
    void escapesCustomerInput() {
        var c = OrderMailTemplate.build(event(Kind.PLACED, "<script>alert(1)</script>", null), "HaQua", "");
        assertThat(c.html()).doesNotContain("<script>").contains("&lt;script&gt;");
        assertThat(c.text()).contains("Mã đơn: HQ-261214-AB12");
    }

    /** Xuất mail mẫu ra target/mail-preview/ để mở bằng trình duyệt xem giao diện. */
    @Test
    void writesPreviews() throws Exception {
        java.nio.file.Path dir = java.nio.file.Path.of("target", "mail-preview");
        java.nio.file.Files.createDirectories(dir);
        for (Kind k : Kind.values()) {
            var c = OrderMailTemplate.build(event(k, "Nguyễn Văn An", k == Kind.CANCELLED ? "Khách hủy đơn" : null),
                    "HaQua", "http://localhost:4200");
            java.nio.file.Files.writeString(dir.resolve(k.name().toLowerCase() + ".html"), c.html());
        }
        assertThat(dir.resolve("placed.html")).exists();
    }
}
