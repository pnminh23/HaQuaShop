# Hướng dẫn cấu hình email đơn hàng

Hệ thống tự gửi email cho khách vào 3 thời điểm:

| Thời điểm | Tiêu đề email | Khi nào |
|---|---|---|
| Đặt hàng | `[HaQua] Đã nhận đơn hàng HQ-…` | Ngay sau khi đặt hàng thành công |
| Thanh toán | `[HaQua] Đã nhận thanh toán đơn HQ-…` | Khi tiền về (SePay xác nhận) |
| Hủy đơn | `[HaQua] Đơn hàng HQ-… đã được hủy` | Khách hủy, nhân viên hủy, hoặc đơn QR quá hạn tự hủy |

Email gửi tới email khách nhập lúc đặt hàng; nếu đơn không có email thì dùng email tài khoản; không có cả hai thì bỏ qua.
Gửi ở luồng riêng sau khi đơn đã lưu, nên SMTP lỗi chỉ ghi log, không làm hỏng đơn.

## Cấu hình

Điền vào `backend/.env` (mẫu ở `backend/.env.example`):

```properties
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=tai-khoan@gmail.com
MAIL_PASSWORD=mat-khau-ung-dung-16-ky-tu
MAIL_FROM=
MAIL_SHOP_NAME=HaQua
HAQUA_SITE_URL=http://localhost:4200
```

- **Để trống `MAIL_HOST`** = không gửi thật, backend chỉ ghi log dòng `[Email chưa bật…]` (phù hợp khi dev).
- **Gmail**: bật xác minh 2 bước, rồi tạo *Mật khẩu ứng dụng* tại <https://myaccount.google.com/apppasswords>. Dùng mật khẩu 16 ký tự đó cho `MAIL_PASSWORD`, không dùng mật khẩu đăng nhập Gmail.
- Dịch vụ khác (Brevo, Mailgun, SendGrid…): đổi `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` theo nhà cung cấp (cổng 587 + STARTTLS).
- `MAIL_FROM` để trống thì dùng `MAIL_USERNAME`. Một số nhà cung cấp yêu cầu địa chỉ gửi đã xác minh.
- `HAQUA_SITE_URL` là địa chỉ website thật khi lên production, dùng cho nút **Xem đơn hàng** trong mail.
- Không commit `.env`.

## Kiểm tra

1. Điền cấu hình, chạy lại backend.
2. Đặt một đơn trên website, nhập email của bạn ở bước thanh toán.
3. Hộp thư nhận email "Đã nhận đơn hàng". Hủy đơn ở trang tra cứu để nhận email hủy.
4. Không thấy mail: xem log backend (`Gửi email … thất bại: …` cho biết lý do, ví dụ sai mật khẩu ứng dụng) và kiểm tra thư mục Spam.

Xem thử giao diện email mà không cần SMTP: chạy `./mvnw test -Dtest=OrderMailTemplateTest`, rồi mở các file trong `backend/target/mail-preview/`.

## Mã nguồn

- `service/OrderMailTemplate.java`: giao diện email (HTML + bản chữ thuần). Mọi dữ liệu khách nhập đều được escape.
- `service/EmailService.java`: gửi mail qua SMTP, chạy sau khi giao dịch commit.
- `OrderService`: phát `OrderMailEvent` khi đặt hàng, nhận thanh toán, hủy đơn.
