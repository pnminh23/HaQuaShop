package vn.haqua.shop.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import vn.haqua.shop.config.AppProperties;
import vn.haqua.shop.dto.SepayWebhook;
import vn.haqua.shop.exception.ApiException;
import vn.haqua.shop.repository.SepayTransactionRepository;
import vn.haqua.shop.service.SepaySignature;
import vn.haqua.shop.service.SepayWebhookService;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final SepayWebhookService service;
    private final AppProperties props;
    private final ObjectMapper json;
    private final SepayTransactionRepository transactions;

    /** Nhận body thô vì chữ ký tính trên đúng các byte SePay gửi. */
    @PostMapping("/sepay/webhook")
    Map<String, Boolean> sepay(@RequestBody byte[] body,
            @RequestHeader(value = "X-SePay-Signature", required = false) String signature,
            @RequestHeader(value = "X-SePay-Timestamp", required = false) String timestamp) {
        if (!SepaySignature.verify(props.sepay().webhookSecret(), body, signature, timestamp, Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Chữ ký không hợp lệ");
        }
        SepayWebhook webhook;
        try {
            webhook = json.readValue(body, SepayWebhook.class);
        } catch (JacksonException e) {
            throw ApiException.badRequest("Dữ liệu webhook không hợp lệ");
        }
        process(webhook);
        return Map.of("success", true);
    }

    /** Lỗi xử lý phải thành 5xx để SePay gửi lại; 4xx hoặc trang /error (bị chặn 401) làm mất dấu khoản tiền. */
    private void process(SepayWebhook webhook) {
        try {
            service.handle(webhook);
        } catch (RuntimeException e) {
            // hai bản gửi cùng lúc: bản kia đã ghi xong thì coi như thành công
            if (e instanceof DataIntegrityViolationException && transactions.existsBySepayId(webhook.id())) {
                return;
            }
            log.error("Không xử lý được giao dịch SePay {}", webhook.id(), e);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa xử lý được, vui lòng gửi lại");
        }
    }
}
