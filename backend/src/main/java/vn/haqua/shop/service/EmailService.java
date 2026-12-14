package vn.haqua.shop.service;

import jakarta.mail.internet.MimeMessage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import vn.haqua.shop.config.AppProperties;
import vn.haqua.shop.event.OrderMailEvent;

/**
 * Gửi email đơn hàng (đặt hàng, đã thanh toán, hủy đơn). Chạy sau khi giao dịch commit và ở luồng riêng, lỗi SMTP
 * chỉ ghi log, không làm hỏng đơn. Chưa cấu hình MAIL_HOST thì không có JavaMailSender → chỉ ghi log.
 */
@Slf4j
@Service
public class EmailService {

    private final ObjectProvider<JavaMailSender> senderProvider;
    private final AppProperties.Mail mail;
    private final String username;

    public EmailService(ObjectProvider<JavaMailSender> senderProvider, AppProperties props,
                        org.springframework.core.env.Environment env) {
        this.senderProvider = senderProvider;
        this.mail = props.mail();
        this.username = env.getProperty("spring.mail.username", "");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderMail(OrderMailEvent e) {
        send(e);
    }

    void send(OrderMailEvent e) {
        if (e.toEmail() == null || e.toEmail().isBlank()) {
            log.debug("Đơn {} không có email, bỏ qua mail {}", e.orderCode(), e.kind());
            return;
        }
        JavaMailSender sender = senderProvider.getIfAvailable();
        OrderMailTemplate.Content c = OrderMailTemplate.build(e, mail.shopName(), mail.siteUrl());
        if (sender == null) {
            log.info("[Email chưa bật: thiếu MAIL_HOST] gửi tới {}: {}", e.toEmail(), c.subject());
            return;
        }
        try {
            MimeMessage msg = sender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            String from = mail.from() == null || mail.from().isBlank() ? username : mail.from();
            if (!from.isBlank()) {
                h.setFrom(from, mail.shopName());
            }
            h.setTo(e.toEmail());
            h.setSubject(c.subject());
            h.setText(c.text(), c.html()); // bản chữ thuần + HTML
            sender.send(msg);
            log.info("Đã gửi email {} đơn {} tới {}", e.kind(), e.orderCode(), e.toEmail());
        } catch (Exception ex) {
            log.warn("Gửi email {} đơn {} thất bại: {}", e.kind(), e.orderCode(), ex.toString());
        }
    }
}
