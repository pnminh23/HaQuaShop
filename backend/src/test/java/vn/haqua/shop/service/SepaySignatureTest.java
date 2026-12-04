package vn.haqua.shop.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;

class SepaySignatureTest {

    private static final Instant NOW = Instant.ofEpochSecond(1_800_000_000L);
    private static final String TS = "1800000000";
    private static final byte[] BODY = "{\"id\":1}".getBytes(StandardCharsets.UTF_8);

    private static String sign(String secret, String ts, byte[] body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        mac.update((ts + ".").getBytes(StandardCharsets.UTF_8));
        return "sha256=" + HexFormat.of().formatHex(mac.doFinal(body));
    }

    @Test
    void acceptsValidSignature() throws Exception {
        assertThat(SepaySignature.verify("s", BODY, sign("s", TS, BODY), TS, NOW)).isTrue();
    }

    @Test
    void rejectsTamperedBody() throws Exception {
        byte[] other = "{\"id\":2}".getBytes(StandardCharsets.UTF_8);
        assertThat(SepaySignature.verify("s", other, sign("s", TS, BODY), TS, NOW)).isFalse();
    }

    @Test
    void rejectsTimestampOutsideFiveMinutes() throws Exception {
        for (String ts : new String[] {"1799999699", "1800000301"}) {
            assertThat(SepaySignature.verify("s", BODY, sign("s", ts, BODY), ts, NOW)).as(ts).isFalse();
        }
    }

    @Test
    void rejectsMissingOrMalformedHeaders() throws Exception {
        assertThat(SepaySignature.verify("s", BODY, null, TS, NOW)).isFalse();
        assertThat(SepaySignature.verify("s", BODY, sign("s", TS, BODY), null, NOW)).isFalse();
        assertThat(SepaySignature.verify("s", BODY, sign("s", TS, BODY), "abc", NOW)).isFalse();
    }

    @Test
    void rejectsEverythingWhenSecretNotConfigured() throws Exception {
        assertThat(SepaySignature.verify("", BODY, sign("x", TS, BODY), TS, NOW)).isFalse();
        assertThat(SepaySignature.verify(null, BODY, sign("x", TS, BODY), TS, NOW)).isFalse();
    }
}
