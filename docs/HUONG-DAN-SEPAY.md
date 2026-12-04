# Hướng dẫn cài và kết nối SePay

Thanh toán chuyển khoản QR của HaQua, chạy ở **Test mode** (không dùng tiền thật).

> **Không chuyển khoản thật khi đang thử.** Chỉ dùng nút "Mô phỏng giao dịch" trên SePay.

## Cách hoạt động

```
Khách đặt đơn "Chuyển khoản QR"  →  web hiện mã VietQR, hỏi trạng thái mỗi 5 giây
Bạn bấm "Mô phỏng giao dịch"     →  SePay phát webhook
SePay CLI trên máy bạn           →  chuyển tiếp tới backend (localhost:8080)
Backend kiểm chữ ký, số tiền     →  đơn thành "Đã thanh toán" + "Đã xác nhận"
```

SePay không gọi thẳng được vào `localhost`, nên khi chạy trên máy cá nhân **bắt buộc phải có SePay CLI đang chạy**.

## 1. Thiết lập trên my.sepay.vn

Đăng nhập [my.sepay.vn](https://my.sepay.vn), bật **Test mode** ở thanh bên (có dải vàng "Test mode: dữ liệu không ảnh hưởng tài khoản thật"). Tài khoản không phải Admin cần được cấp quyền "Cho phép truy cập Test mode".

### 1.1. Tài khoản ngân hàng thử

**Test mode → Tài khoản ngân hàng → Thêm tài khoản**, chọn tạo mới. Không chọn "Sao chép từ Live". Ghi lại ngân hàng, số tài khoản (SePay tự cấp) và tên chủ tài khoản.

### 1.2. Cấu trúc mã thanh toán

Trong cấu hình chung của Test mode, mục cấu trúc mã thanh toán:

| Mục | Giá trị |
|---|---|
| Tiền tố | `HQ` |
| Hậu tố tối thiểu | `10` |
| Hậu tố tối đa | `10` |
| Kiểu ký tự | Số và chữ |

Nếu bỏ qua bước này, backend vẫn tìm mã đơn trong nội dung chuyển khoản.

### 1.3. Webhook

**Test mode → Tích hợp Webhook → Thêm webhook**:

1. **Cơ bản:** cách nhận **Nhận qua SePay CLI**, loại giao dịch **Tiền vào**, định dạng **JSON**, bật **Tự động gửi lại khi server trả lỗi**.
2. **Tài khoản:** chọn tài khoản ở bước 1.1.
3. **Bảo mật:** chọn **HMAC-SHA256**, tạo Secret Key và **chép ngay** (sau khi lưu chỉ còn thấy 4 ký tự cuối).

Ghi lại **ID webhook**. Đó là chuỗi đứng sau `--webhook` trong lệnh SePay hiện ra sau khi lưu. ID này **khác** Secret Key.

## 2. Cấu hình backend

Thêm vào `backend/.env` (mẫu ở `backend/.env.example`):

```properties
SEPAY_BANK=MBBank
SEPAY_ACCOUNT_NUMBER=<số tài khoản ở bước 1.1>
SEPAY_ACCOUNT_NAME=<tên chủ tài khoản>
SEPAY_WEBHOOK_SECRET=<Secret Key ở bước 1.3>
SEPAY_TEST_MODE=true
```

- `SEPAY_BANK` là tên ngắn của đúng ngân hàng bạn đã chọn.
- Để trống `SEPAY_BANK` hoặc `SEPAY_ACCOUNT_NUMBER` thì phương thức QR bị từ chối khi đặt hàng.
- `SEPAY_TEST_MODE=true` chỉ để hiện cảnh báo thử nghiệm cạnh mã QR.
- Sửa `.env` xong phải **khởi động lại backend**.
- Không commit `.env`, không gửi Secret Key cho người khác.

## 3. Cài SePay CLI (làm một lần)

Cần Node.js 18 trở lên.

```powershell
npm install -g sepay-cli
sepay version
sepay login
```

`sepay login` mở trình duyệt để bạn xác nhận thiết bị.

## 4. Chạy thử

Terminal 1, tại thư mục gốc dự án:

```powershell
npm run dev
```

Terminal 2, **để mở trong suốt lúc thử**:

```powershell
sepay webhook listen --webhook <ID_WEBHOOK> --forward localhost:8080/api/payments/sepay/webhook --print
```

Phải ghi đủ địa chỉ sau `--forward`. Lệnh SePay gợi ý sẵn dùng `localhost:3000`, **không đúng** với dự án này. Nếu bạn đổi cổng backend (`BACKEND_PORT`) thì đổi cả ở đây.

Sau đó:

1. Đặt một đơn trên http://localhost:4200, chọn **Chuyển khoản QR**.
2. Trên SePay: **Test mode → Mô phỏng giao dịch**. Chọn đúng tài khoản, **Tiền vào**, nhập đúng **số tiền** và **nội dung** đang hiện trên web, rồi gửi.
3. Trong khoảng 5 giây web đổi sang **✓ Đã nhận thanh toán**.

Mã QR đếm ngược 30 phút; đơn chưa trả bị hủy sau 40 phút.

## 5. Xử lý lỗi

**Web đứng ở "Đang chờ thanh toán" dù SePay báo thành công.** Trạng thái trên SePay không có nghĩa là backend đã nhận. Xem cửa sổ CLI:

| Thấy gì | Nguyên nhân thường gặp | Cách xử lý |
|---|---|---|
| Không có cửa sổ CLI, hoặc không hiện sự kiện | CLI chưa chạy, hoặc sai ID webhook | Chạy lại lệnh ở mục 4, rồi mô phỏng lại |
| Không kết nối được | Backend chưa chạy hoặc sai cổng | Kiểm tra `npm run dev` và địa chỉ `--forward` |
| 404 hoặc 401 và địa chỉ sai | `--forward` thiếu đường dẫn hoặc trỏ nhầm cổng | Dùng đúng địa chỉ ở mục 4 |
| 401 `Chữ ký không hợp lệ` | `SEPAY_WEBHOOK_SECRET` sai, chưa khởi động lại backend, hoặc máy lệch giờ quá 5 phút | Tạo lại Secret Key, cập nhật `.env`, khởi động lại |
| 503 | Backend lỗi khi xử lý | Xem log backend |
| 200 nhưng đơn không đổi | Sai số tiền, nội dung hoặc tài khoản | Xem bảng `sepay_transactions` |

CLI báo không dùng được ở production thì thêm `--env sandbox`.

**Cột `outcome` trong `sepay_transactions`:**

| Giá trị | Ý nghĩa |
|---|---|
| `MATCHED` | Khớp, đơn đã thanh toán |
| `UNDERPAID` | Chuyển thiếu, đơn vẫn chờ (không cộng dồn nhiều lần) |
| `LATE` | Tiền về sau khi đơn đã hủy |
| `DUPLICATE` | Đơn đã thanh toán trước đó |
| `UNMATCHED` | Không tìm thấy đơn QR tương ứng |
| `IGNORED` | Không phải tiền vào, hoặc sai số tài khoản |

Các khoản `UNDERPAID`, `LATE`, `DUPLICATE`, `UNMATCHED` phải xử lý tay; chưa có màn hình admin và chưa hoàn tiền tự động.

## 6. Khi đưa lên server

Không cần CLI. Tạo webhook **Gửi tới URL của tôi** với địa chỉ `https://<tên-miền>/api/payments/sepay/webhook`, dùng HMAC-SHA256, rồi đặt các biến `SEPAY_*` trên server.

Chuyển sang nhận tiền thật cần liên kết tài khoản ngân hàng thật, tạo webhook ở chế độ Live và đặt `SEPAY_TEST_MODE=false`. Phần này **chưa được thử** trong dự án.

## Tham khảo

- [Test mode](https://developer.sepay.vn/vi/tien-ich-khac/test-mode)
- [Tạo webhook trong Test mode](https://developer.sepay.vn/vi/tien-ich-khac/test-mode/tao-webhook)
- [Xác thực webhook](https://developer.sepay.vn/vi/sepay-webhooks/xac-thuc)
- [Nhận webhook bằng CLI](https://developer.sepay.vn/vi/agents/cli/webhook-listen)
