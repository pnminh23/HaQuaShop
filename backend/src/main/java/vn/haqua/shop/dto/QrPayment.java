package vn.haqua.shop.dto;

import java.time.Instant;

/** Thông tin chuyển khoản QR hiển thị cho khách. */
public record QrPayment(String imageUrl, String bank, String accountNumber, String accountName, long amount,
        String content, Instant expiresAt, boolean testMode) {
}
