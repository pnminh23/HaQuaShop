package vn.haqua.shop.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "haqua")
public record AppProperties(Jwt jwt, Cors cors, Shop shop, Sepay sepay, Llm llm, Mail mail, Seed seed) {

    public record Jwt(String secret, Duration accessTtl, Duration refreshTtl) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Shop(long freeShipThreshold, long standardShipFee, long expressShipFee,
                       int lowStockThreshold, int qrExpireMinutes, long greenPointRate) {
    }

    public record Sepay(String bank, String accountNumber, String accountName, String webhookSecret,
                        boolean testMode) {
    }

    /** LLM theo chuẩn OpenAI-compatible (Groq, OpenRouter, Ollama…). */
    public record Llm(String baseUrl, String apiKey, String model, Duration timeout, int maxTokens,
                      double temperature, String reasoningEffort) {
    }

    /** Email giao dịch gửi khách. Chỉ gửi thật khi có spring.mail.host (MAIL_HOST); không có thì chỉ ghi log. */
    public record Mail(String from, String shopName, String siteUrl) {
    }

    public record Seed(boolean enabled) {
    }
}
