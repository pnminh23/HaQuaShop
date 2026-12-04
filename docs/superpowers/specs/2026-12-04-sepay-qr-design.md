# Thanh toán chuyển khoản QR qua SePay (chế độ thử nghiệm)

Ngày: 2026-12-04 · Trạng thái: chờ duyệt

## Mục tiêu

Khách chọn "Chuyển khoản QR", thấy ảnh VietQR, và đơn tự chuyển sang **Đã thanh toán + Đã xác nhận** khi SePay gửi webhook. Giai đoạn này chạy ở chế độ thử nghiệm, test bằng "Mô phỏng giao dịch", không dùng tiền thật.

Thành công khi: đặt đơn, mô phỏng giao dịch trên my.sepay.vn, màn hình khách tự báo thành công, admin thấy đơn đã thanh toán.

## Ngoài phạm vi

- Cổng thanh toán SePay (thẻ, trang thanh toán của SePay).
- Ví điện tử, thẻ, trả góp: giữ nguyên bản giả lập hiện có.
- Hoàn tiền tự động.
- Màn hình admin đối soát giao dịch.
- Cộng dồn nhiều lần chuyển thiếu.

## Các cách đã cân nhắc

| Cách | Được | Mất |
|---|---|---|
| **A. VietQR + Webhook** (đã chọn) | Khách ở lại web HaQua, khớp luồng `QR` sẵn có, sửa ít | Chỉ chuyển khoản |
| B. Cổng thanh toán SePay (Sandbox) | Có trang thanh toán sẵn | Phải chuyển trang, thêm Merchant ID, Secret Key, trang kết quả; sửa nhiều |

## Luồng

1. Khách đặt hàng với `QR`. Server tạo đơn và một giao dịch `PENDING` như hiện tại.
2. Server trả về: URL ảnh QR, ngân hàng, số tài khoản, tên chủ tài khoản, số tiền, nội dung chuyển khoản, thời điểm hết hạn, cờ chế độ thử nghiệm.
3. Màn hình đặt hàng hiện các thông tin này và hỏi trạng thái thanh toán mỗi 5 giây.
4. SePay gọi `POST /api/payments/sepay/webhook`.
5. Server kiểm tra, ghi nhận giao dịch, cập nhật đơn.
6. Màn hình khách chuyển sang "Đã nhận thanh toán".

## Ảnh QR

`https://vietqr.app/img?acc=<số TK>&bank=<ngân hàng>&amount=<tổng>&des=<nội dung>` (tham số được URL-encode).

Nội dung chuyển khoản là mã đơn bỏ gạch: `HQ-261204-ABCD` → `HQ261204ABCD`.

## Webhook

**Xác thực: HMAC-SHA256.** Header `X-SePay-Signature: sha256=<hex>` và `X-SePay-Timestamp`. Chuỗi ký là `{timestamp}.{raw body}`. Từ chối nếu sai chữ ký, lệch giờ quá 300 giây, hoặc chưa cấu hình secret.

**Trả lời thành công:** HTTP 200 với đúng `{"success": true}`. Mọi giao dịch hợp lệ về chữ ký đều trả như vậy, kể cả khi không khớp đơn, để SePay không gửi lại vô ích.

**Xử lý:**

| Trường hợp | Kết quả ghi nhận | Đơn hàng |
|---|---|---|
| `id` đã xử lý rồi | (không ghi thêm) | Không đổi |
| `transferType` khác `in`, hoặc sai số tài khoản | `IGNORED` | Không đổi |
| Không tìm thấy mã đơn, hoặc đơn không dùng `QR` | `UNMATCHED` | Không đổi |
| Số tiền nhỏ hơn tổng đơn | `UNDERPAID` | Vẫn chờ thanh toán |
| Đơn đã hủy (tiền về trễ) | `LATE` | Vẫn hủy, không đánh dấu đã trả |
| Đơn đã thanh toán (chuyển lần hai) | `DUPLICATE` | Không đổi |
| Số tiền bằng hoặc lớn hơn tổng đơn | `MATCHED` | `PAID`, `PENDING` → `CONFIRMED` |

Mã đơn lấy từ trường `code`; nếu `null` thì tìm mẫu `HQ\d{6}[A-Z2-9]{4}` trong `content`, không phân biệt hoa thường.

**Bảng mới `sepay_transactions`:** `sepayId` (duy nhất), ngân hàng, số tài khoản, số tiền, nội dung, mã tham chiếu, đơn liên quan (nếu có), kết quả, thời điểm. Dùng để chống xử lý trùng và để tra lại các khoản cần xử lý tay. Các kết quả `UNMATCHED`, `UNDERPAID`, `LATE`, `DUPLICATE` được ghi log cảnh báo.

Nếu đơn bị thay đổi cùng lúc (ví dụ tác vụ hủy đơn quá hạn), `@Version` làm giao dịch thất bại và webhook trả lỗi để SePay gửi lại. Cần bật "Auto-retry on server error" trên SePay.

## Hết hạn và lỗi (bổ sung sau review)

Mã QR hết hạn sau 30 phút, nhưng đơn chỉ bị hủy sau thêm 10 phút để khoản trả sát giờ vẫn được ghi nhận. Màn hình tiếp tục hỏi trạng thái trong 10 phút đó.

Lỗi khi xử lý webhook trả HTTP 503 để SePay gửi lại.

## Hỏi trạng thái

Endpoint mới `GET /api/orders/payment-status?code=&phone=` trả `paymentStatus` và `status`, kiểm tra quyền như tra cứu đơn, giới hạn tần suất riêng (30 lần/phút/IP). Không dùng `/lookup` vì giới hạn 10 lần/phút của nó thấp hơn nhịp hỏi 12 lần/phút.

Màn hình ngừng hỏi khi đã thanh toán, đơn bị hủy, hết hạn, hoặc khách rời trang.

## Giao diện

```
Đặt hàng thành công!  #HQ-261204-ABCD
┌──────────────────────────────────────┐
│ ⚠ CHẾ ĐỘ THỬ NGHIỆM – không chuyển   │
│   tiền thật                          │
│        [ ảnh VietQR ]                │
│  Ngân hàng · Số TK · Chủ TK          │
│  Số tiền: 350.000₫                   │
│  Nội dung: HQ261204ABCD              │
│  ⏳ Đang chờ thanh toán · còn 29:41   │
└──────────────────────────────────────┘
```

Sau khi nhận tiền, khung này đổi thành "✓ Đã nhận thanh toán".

Trang tra cứu đơn cũng hiện lại khung QR cho đơn `QR` còn chờ thanh toán, để khách lỡ đóng trang vẫn trả được.

## Cấu hình (`backend/.env`)

```
SEPAY_BANK=
SEPAY_ACCOUNT_NUMBER=
SEPAY_ACCOUNT_NAME=
SEPAY_WEBHOOK_SECRET=
SEPAY_TEST_MODE=true
```

Thiếu ngân hàng hoặc số tài khoản thì đặt hàng bằng `QR` bị từ chối với thông báo rõ ràng, không tạo đơn.

## Thay thế phần cũ

Bỏ endpoint `/api/payments/webhook`, chữ ký tự đặt và `PAYMENT_WEBHOOK_SECRET`. Cập nhật `SecurityConfig`, `.env.example` và `README.md`.

## Thiết lập trên SePay (làm tay)

1. Bật Test mode, thêm tài khoản bằng **"Tạo thủ công"** (không "Sao chép từ LIVE").
2. Cấu trúc mã thanh toán: tiền tố `HQ`, hậu tố 10 ký tự (tối thiểu = tối đa = 10), "Số và chữ".
3. Tạo webhook: loại tiền vào, HMAC-SHA256, bật tự gửi lại.
4. Chạy local: dùng SePay CLI (`sepay login`, `sepay webhook listen --forward ...`) hoặc tunnel.

## Kiểm thử

- Unit test chữ ký (đúng, sai, quá hạn) và từng dòng trong bảng xử lý.
- Chạy thử đầu cuối bằng "Mô phỏng giao dịch".

## Cần xác nhận khi làm

- Tài liệu SePay mô tả chưa thống nhất về secret HMAC trong Test mode. Nếu trang tạo webhook không cho lấy secret, đổi sang API Key (`Authorization: Apikey <key>`).
- Các thông số SePay ở trên lấy từ tài liệu, chưa thử với tài khoản thật.

## Người code tự quyết

Tên class, cách tổ chức DTO, kiểu dáng khung QR.
