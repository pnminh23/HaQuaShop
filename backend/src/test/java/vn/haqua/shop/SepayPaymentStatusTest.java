package vn.haqua.shop;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import vn.haqua.shop.dto.OrderDtos.CheckoutResponse;
import vn.haqua.shop.enums.PaymentMethod;

@AutoConfigureMockMvc
class SepayPaymentStatusTest extends SepayTestSupport {

    @Autowired MockMvc mvc;

    /** Mỗi test một IP riêng để không dùng chung hạn mức. */
    private ResultActions call(String path, CheckoutResponse order, String phone, String ip) throws Exception {
        return mvc.perform(get("/api/orders/" + path).param("code", order.orderCode()).param("phone", phone)
                .with(r -> {
                    r.setRemoteAddr(ip);
                    return r;
                }));
    }

    @Test
    void returnsStatusToTheOwnerPhone() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        call("payment-status", res, PHONE, "10.0.0.1").andExpect(status().isOk())
                .andExpect(content().json("{\"paymentStatus\":\"UNPAID\",\"status\":\"PENDING\"}"));
    }

    @Test
    void wrongPhoneGetsNotFound() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        call("payment-status", res, "0900000000", "10.0.0.2").andExpect(status().isNotFound());
    }

    @Test
    void allowsPollingFasterThanLookupLimit() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        for (int i = 0; i < 15; i++) {
            call("payment-status", res, PHONE, "10.0.0.3").andExpect(status().isOk());
        }
    }

    @Test
    void lookupShowsQrOnlyWhileWaitingForPayment() throws Exception {
        var res = placeOrder(PaymentMethod.QR);
        call("lookup", res, PHONE, "10.0.0.4")
                .andExpect(jsonPath("$.qrPayment.content").value(res.qr().content()));

        orderService.cancelByCustomer(res.orderCode(), PHONE, null);
        call("lookup", res, PHONE, "10.0.0.4").andExpect(jsonPath("$.qrPayment").value((Object) null));

        var cod = placeOrder(PaymentMethod.COD);
        call("lookup", cod, PHONE, "10.0.0.4").andExpect(jsonPath("$.qrPayment").value((Object) null));
    }
}
