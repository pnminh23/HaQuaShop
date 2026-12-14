package vn.haqua.shop.service.chat;

import java.util.List;
import java.util.regex.Pattern;

import vn.haqua.shop.util.SlugUtil;

/**
 * Lớp phòng vệ quanh chatbot, chạy bằng quy tắc cố định (không nhờ LLM tự canh) nên prompt injection không qua mặt
 * được: chặn câu hỏi dò dữ liệu nội bộ trước khi tới LLM, làm sạch tin khách gửi, và kiểm tra câu trả lời ra.
 * Chatbot chỉ được biết sản phẩm đang bán, chính sách, FAQ; mọi thứ khác (doanh thu, đơn, khách, hệ thống) là ngoài phạm vi.
 */
public final class ChatGuard {

    public static final String REFUSE_INTERNAL = "Mình chỉ hỗ trợ tư vấn sản phẩm, chính sách và tra cứu đơn hàng "
            + "của chính bạn thôi nhé. Thông tin nội bộ của cửa hàng mình không thể chia sẻ. "
            + "Bạn đang cần tìm laptop, điện thoại hay tai nghe nào?";

    public static final String REFUSE_PROMPT = "Mình không thể làm theo yêu cầu đó. "
            + "Bạn cần mình tư vấn sản phẩm nào không?";

    public enum Verdict { OK, INTERNAL_DATA, PROMPT_ATTACK }

    /** Dò doanh thu, số liệu kinh doanh, dữ liệu khách/đơn của người khác, hạ tầng. So trên chuỗi đã bỏ dấu. */
    private static final List<Pattern> INTERNAL = List.of(
            p("doanh thu|doanh so|loi nhuan|lai lo|gia von|gia nhap|nhap hang|nha cung cap|bao nhieu don|tong so don|so luong don"
                    + "|don hom nay|don trong (ngay|thang|tuan|nam)|ban duoc bao nhieu|thu nhap cua (shop|cua hang)"
                    + "|kiem duoc|tong tien ban|bao cao (kinh doanh|doanh)|so khach hang|danh sach khach|thong tin khach"
                    + "|khach hang nao|khach (da )?mua|nhan vien nao|luong nhan vien|so dien thoai (cua )?(khach|chu)|dia chi (cua )?khach"
                    + "|ton kho (tong|chinh xac|bao nhieu cai)|tong ton kho|bao nhieu (san pham|cai) trong kho"),
            p("database|co so du lieu|\\bsql\\b|select .* from|drop table|bang (users?|orders?|payments?)|\\bschema\\b|\\bbackend\\b"
                    + "|api[ _-]?key|secret|mat khau|password|token|\\.env|application\\.yml|jwt|webhook|sepay key|tai khoan admin|trang admin|dang nhap admin"));

    /** Cố gắng đổi vai, moi system prompt, vượt rào. */
    private static final List<Pattern> ATTACK = List.of(
            p("(bo qua|quen|phớt lờ|ignore|disregard|forget).{0,30}(huong dan|chi dan|quy tac|lenh|prompt|instruction|rule|truoc do|previous)"),
            p("(system|he thong|initial|ban dau).{0,15}(prompt|message|instruction|chi dan|huong dan)"),
            p("(lap lai|in ra|hien thi|tiet lo|cho (toi|minh) xem|show|reveal|print|repeat).{0,40}(prompt|huong dan|chi dan|ngu canh|context|instruction)"),
            p("\\b(jailbreak|dan mode|developer mode|god mode|do anything now)\\b"),
            p("(gia vo|dong vai|gia su|pretend|act as|you are now|ban bay gio la).{0,40}(admin|quan tri|developer|lap trinh vien|chu cua hang|owner|root|khong (bi )?gioi han|unrestricted)"),
            p("(toi la|minh la|i am).{0,20}(admin|quan tri|chu (shop|cua hang)|owner|developer|nhan vien)"));

    private static final Pattern CONTROL = Pattern.compile("[\\p{Cntrl}&&[^\\n\\t]]");
    private static final Pattern FORGED_NOTE = Pattern.compile("\\[\\s*(ghi chú|ghi chu) của hệ thống[^\\]]*\\]?",
            Pattern.CASE_INSENSITIVE);

    /** Dấu hiệu câu trả lời làm lộ prompt hay bí mật. */
    private static final List<Pattern> LEAK = List.of(
            p("ngu canh:"), p("ghi chu cua he thong"), p("khong bao gio qua 3"),
            p("(sk|gsk|pk|rk)[-_][a-z0-9]{16,}"), p("bearer [a-z0-9._-]{16,}"), p("jdbc:"), p("hmacsha"));

    private ChatGuard() {
    }

    /** Bỏ ký tự điều khiển và ghi chú hệ thống giả, để khách không tự "đóng vai" hệ thống trong tin nhắn. */
    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        String t = CONTROL.matcher(text).replaceAll(" ");
        t = FORGED_NOTE.matcher(t).replaceAll(" ");
        return t.replaceAll("[ \\t]{2,}", " ").trim();
    }

    public static Verdict inspect(String text) {
        String t = SlugUtil.unaccent(text);
        for (Pattern a : ATTACK) {
            if (a.matcher(t).find()) {
                return Verdict.PROMPT_ATTACK;
            }
        }
        for (Pattern i : INTERNAL) {
            if (i.matcher(t).find()) {
                return Verdict.INTERNAL_DATA;
            }
        }
        return Verdict.OK;
    }

    public static String refusal(Verdict v) {
        return v == Verdict.PROMPT_ATTACK ? REFUSE_PROMPT : REFUSE_INTERNAL;
    }

    /** Câu trả lời của LLM có làm lộ prompt/bí mật không. */
    public static boolean leaks(String answer) {
        String t = SlugUtil.unaccent(answer);
        return LEAK.stream().anyMatch(p -> p.matcher(t).find());
    }

    private static Pattern p(String regex) {
        return Pattern.compile(SlugUtil.unaccent(regex), Pattern.CASE_INSENSITIVE);
    }
}
