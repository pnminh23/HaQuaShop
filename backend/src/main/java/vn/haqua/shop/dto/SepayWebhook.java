package vn.haqua.shop.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Payload webhook biến động số dư của SePay (chỉ giữ các trường dùng đến). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SepayWebhook(long id, String gateway, String transactionDate, String accountNumber, String code,
        String content, String transferType, long transferAmount, String referenceCode) {
}
