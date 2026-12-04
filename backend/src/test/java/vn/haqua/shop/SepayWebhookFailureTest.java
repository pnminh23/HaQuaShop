package vn.haqua.shop;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import vn.haqua.shop.repository.SepayTransactionRepository;
import vn.haqua.shop.service.SepayWebhookService;

/** Xử lý lỗi thì phải trả 5xx để SePay gửi lại, nếu không khoản tiền sẽ mất dấu. */
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:sepay-fail;DB_CLOSE_DELAY=-1")
class SepayWebhookFailureTest extends SepayTestSupport {

    @Autowired MockMvc mvc;
    @MockitoBean SepayWebhookService service;
    @MockitoBean SepayTransactionRepository transactions;

    private ResultActions send() throws Exception {
        String body = "{\"id\":7,\"transferType\":\"in\",\"transferAmount\":1}";
        String ts = String.valueOf(Instant.now().getEpochSecond());
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("test-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String sig = HexFormat.of().formatHex(mac.doFinal((ts + "." + body).getBytes(StandardCharsets.UTF_8)));
        return mvc.perform(post("/api/payments/sepay/webhook").contentType("application/json")
                .header("X-SePay-Signature", "sha256=" + sig).header("X-SePay-Timestamp", ts).content(body));
    }

    @Test
    void versionConflictAsksSepayToRetry() throws Exception {
        when(service.handle(any())).thenThrow(new OptimisticLockingFailureException("conflict"));
        send().andExpect(status().isServiceUnavailable());
    }

    @Test
    void unexpectedErrorAsksSepayToRetry() throws Exception {
        when(service.handle(any())).thenThrow(new IllegalStateException("db down"));
        send().andExpect(status().isServiceUnavailable());
    }

    @Test
    void concurrentDuplicateDeliveryStillSucceeds() throws Exception {
        when(service.handle(any())).thenThrow(new DataIntegrityViolationException("unique sepayId"));
        when(transactions.existsBySepayId(7)).thenReturn(true);
        send().andExpect(status().isOk()).andExpect(content().json("{\"success\":true}"));
    }
}
