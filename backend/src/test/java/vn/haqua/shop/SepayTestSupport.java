package vn.haqua.shop;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import vn.haqua.shop.dto.CartDtos.AddItemRequest;
import vn.haqua.shop.dto.CartKey;
import vn.haqua.shop.dto.OrderDtos.CheckoutRequest;
import vn.haqua.shop.dto.OrderDtos.CheckoutResponse;
import vn.haqua.shop.dto.ProductFilter;
import vn.haqua.shop.enums.PaymentMethod;
import vn.haqua.shop.enums.ShippingMethod;
import vn.haqua.shop.repository.OrderRepository;
import vn.haqua.shop.service.CartService;
import vn.haqua.shop.service.OrderService;
import vn.haqua.shop.service.ProductService;

/** Cấu hình SePay + H2 riêng dùng chung cho các test thanh toán (không đụng backend/.env). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sepay;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "haqua.seed.enabled=true", "haqua.import.dir=",
        "haqua.upload-dir=target/test-uploads",
        "haqua.shop.qr-expire-minutes=30",
        "haqua.sepay.bank=MBBank", "haqua.sepay.account-number=0123456789",
        "haqua.sepay.account-name=NGUYEN VAN A", "haqua.sepay.webhook-secret=test-secret",
        "haqua.sepay.test-mode=true"})
abstract class SepayTestSupport {

    static final String PHONE = "0912345678";

    @Autowired OrderService orderService;
    @Autowired OrderRepository orderRepository;
    @Autowired CartService carts;
    @Autowired ProductService products;

    CheckoutResponse placeOrder(PaymentMethod method) {
        return placeOrder(method, null);
    }

    CheckoutResponse placeOrder(PaymentMethod method, String email) {
        CartKey key = new CartKey(null, "sepay-" + UUID.randomUUID());
        Long variant = products.search(new ProductFilter(null, null, null, null, null, null, null, "popular", null), 0, 48)
                .page().content().stream().filter(p -> p.defaultVariantId() != null)
                .findFirst().orElseThrow().defaultVariantId();
        carts.addItem(key, new AddItemRequest(variant, 1));
        return orderService.placeOrder(key, new CheckoutRequest("Khách Test", PHONE, email, "Hà Nội", "Phường 1",
                "1 Đường A", null, ShippingMethod.STANDARD, method, null, null));
    }
}
