# HaQua Shop – Hướng dẫn đọc code cho người không chuyên

Tài liệu này giúp bạn trả lời 3 câu hỏi, **không cần biết lập trình**:

1. Hệ thống gồm những phần nào? → [Phần 1](#1-bức-tranh-tổng-thể) và [Phần 2](#2-bản-đồ-thư-mục)
2. Muốn tìm đoạn code của một thứ nhìn thấy trên màn hình thì làm sao? → [Phần 3](#3-cách-tìm-code)
3. Khi khách bấm một nút, chuyện gì xảy ra phía sau? → [Phần 5](#5-luồng-đi-của-từng-chức-năng)

> Tên file trong tài liệu là đường link, giữ `Ctrl` và bấm (hoặc bấm trong chế độ xem trước) để mở.

---

## 1. Bức tranh tổng thể

Hãy hình dung cửa hàng như một **nhà hàng**:

| Trong nhà hàng | Trong HaQua Shop | Tên kỹ thuật | Nằm ở đâu |
|---|---|---|---|
| Phòng ăn, thực đơn | Những gì khách nhìn thấy và bấm | Frontend (Angular) | `frontend/` |
| Người chạy bàn mang phiếu vào bếp | Gửi yêu cầu từ màn hình đi | Service phía giao diện | `frontend/src/app/core/services/` |
| Quầy nhận phiếu | Cửa tiếp nhận yêu cầu | Controller | `backend/.../controller/` |
| Đầu bếp, nơi nắm công thức | **Quy tắc kinh doanh** (tính tiền, trừ kho, kiểm tra mã giảm giá) | Service | `backend/.../service/` |
| Thủ kho | Lấy và cất dữ liệu | Repository | `backend/.../repository/` |
| Các kệ trong kho | Nơi lưu sản phẩm, đơn hàng, khách hàng | Cơ sở dữ liệu (MySQL) | mô tả trong `backend/.../entity/` |

Mọi chức năng đều đi theo cùng một đường:

```
Khách bấm nút
   ↓
Màn hình            (frontend/src/app/features/...)
   ↓
Người gửi yêu cầu   (frontend/src/app/core/services/...)
   ↓   gửi qua địa chỉ dạng /api/...
Controller          (backend: nhận phiếu)
   ↓
Service             (backend: xử lý quy tắc)  ← muốn hiểu "luật" thì đọc ở đây
   ↓
Repository          (backend: đọc/ghi kho)
   ↓
Cơ sở dữ liệu
```

Kết quả đi ngược lại theo đúng đường đó để hiện lên màn hình.

**Quy tắc quan trọng:** giá tiền, tồn kho và mã giảm giá do **backend** quyết định. Giao diện chỉ hiển thị.

---

## 2. Bản đồ thư mục

```
HaQuaShop/
├── frontend/     Giao diện (những gì nhìn thấy)
├── backend/      Bộ não (quy tắc và dữ liệu)
├── scripts/      Lệnh chạy cả hệ thống cùng lúc
├── tools/        Công cụ lấy dữ liệu sản phẩm mẫu
└── docs/         Tài liệu
```

### 2.1. Giao diện: `frontend/src/app/`

| Thư mục | Chứa gì | Khi nào vào đây |
|---|---|---|
| `features/` | **Từng màn hình**, mỗi chức năng một thư mục | Hầu hết trường hợp |
| `layout/` | Khung chung: đầu trang, chân trang, thanh bên quản trị | Sửa menu, đầu trang, chân trang |
| `shared/` | Mảnh ghép dùng lại: thẻ sản phẩm, ngôi sao đánh giá, thanh tiến trình đơn | Thứ xuất hiện ở nhiều màn hình |
| `core/services/` | Nơi giao diện gọi sang backend | Muốn biết màn hình gọi tới đâu |
| `core/guards/` | Chặn người không đủ quyền | Hỏi "ai được vào trang này?" |
| `core/models/` | Mô tả dữ liệu gồm những trường nào | Ít khi cần |

Trong `features/`: `home` (trang chủ), `catalog` (danh sách và chi tiết sản phẩm), `cart` (giỏ hàng), `checkout` (thanh toán), `orders` (tra cứu đơn), `auth` (đăng nhập, đăng ký), `account` (tài khoản), `chat` (khung chat), `admin` (trang quản trị).

**Một màn hình thường gồm 3 file cùng tên:**

| Đuôi file | Vai trò | Ví dụ |
|---|---|---|
| `.html` | **Nội dung**: chữ, nút, ô nhập | `cart-page.html` |
| `.scss` | **Trang trí**: màu, cỡ chữ, khoảng cách | `cart-page.scss` |
| `.ts` | **Hành động**: bấm nút thì làm gì | `cart-page.ts` |

Một số màn hình nhỏ gộp cả ba vào một file `.ts` (ví dụ [order-view.ts](../frontend/src/app/features/admin/order-view.ts), [site-footer.ts](../frontend/src/app/layout/site-footer.ts)). Nếu không thấy file `.html`, hãy tìm trong file `.ts`.

### 2.2. Bộ não: `backend/src/main/java/vn/haqua/shop/`

| Thư mục | Vai trò (nói đơn giản) | Ví dụ tên file |
|---|---|---|
| `controller/` | Danh sách các "cửa" nhận yêu cầu | `CartController` |
| `service/` | **Quy tắc kinh doanh** | `CartService` |
| `repository/` | Tìm và lưu dữ liệu | `CartRepository` |
| `entity/` | Mỗi file là một loại hồ sơ lưu trong kho | `Cart`, `Order`, `Product` |
| `dto/` | Mẫu phiếu gửi đi và nhận về | `CartDtos` |
| `enums/` | Danh sách lựa chọn cố định | `OrderStatus`, `PaymentMethod` |
| `mapper/` | Chuyển hồ sơ trong kho thành phiếu trả về | `OrderMapper` |
| `client/` | Liên hệ hệ thống bên ngoài (AI, cổng thanh toán) | `LlmClient` |
| `event/` | "Chuông báo" nội bộ: đã đặt hàng, đã thanh toán | `OrderPlacedEvent` |
| `config/`, `security/` | Cài đặt và phân quyền | `SecurityConfig` |
| `exception/` | Cách báo lỗi | `ApiException` |
| `bootstrap/` | Nạp dữ liệu mẫu khi khởi động | `DataSeeder` |
| `util/` | Công cụ phụ | `RateLimiter` |

**Mẹo đoán tên:** chức năng "Mã giảm giá" (Coupon) sẽ có `CouponController`, `CouponService`, `CouponRepository`, `Coupon`. File của quản trị thường có chữ `Admin`.

---

## 3. Cách tìm code

Dùng phần mềm **VS Code**, mở nguyên thư mục `HaQuaShop`.

### 3.1. Bốn phím cần nhớ

| Phím | Tác dụng | Dùng khi |
|---|---|---|
| `Ctrl + Shift + F` | Tìm một đoạn chữ **trong mọi file** | Biết chữ trên màn hình |
| `Ctrl + P` | Mở file theo tên | Biết tên file |
| `Ctrl + F` | Tìm chữ trong file đang mở | Đã ở đúng file |
| `Ctrl + bấm chuột` (hoặc `F12`) | Nhảy tới nơi định nghĩa | Muốn biết một hàm làm gì |

Bấm `Alt + ←` để quay lại chỗ vừa đứng.

### 3.2. Cách 1: tìm theo chữ trên màn hình (dễ nhất)

1. Chép đúng đoạn chữ bạn thấy, ví dụ `Mua ngay`.
2. Nhấn `Ctrl + Shift + F`, dán vào.
3. Chọn kết quả nằm trong `frontend/`.

Nếu **không ra kết quả**:

- Chữ có kèm số hoặc tên thay đổi được. Nút `Đặt hàng · 1.200.000₫` thì chỉ tìm `Đặt hàng`.
- Câu thông báo lỗi có thể do backend gửi về. Khi đó kết quả nằm trong `backend/`. Ví dụ `Chỉ hủy được đơn đang Chờ xác nhận` nằm trong [OrderService.java](../backend/src/main/java/vn/haqua/shop/service/OrderService.java).
- Chữ do quản trị viên nhập (tên sản phẩm, banner, cài đặt chatbot) nằm trong cơ sở dữ liệu, không nằm trong code. Hãy sửa ở trang quản trị. Một số dữ liệu mẫu nằm trong [DataSeeder.java](../backend/src/main/java/vn/haqua/shop/bootstrap/DataSeeder.java).
- Chỉ tìm một cụm ngắn, vì câu dài có thể bị ngắt giữa chừng trong code.

### 3.3. Cách 2: tìm theo địa chỉ trang web

Nhìn thanh địa chỉ trình duyệt, ví dụ `localhost:4200/gio-hang`, rồi tra bảng ở [Phần 4](#4-bảng-tra-màn-hình--file). Bảng gốc nằm ở [app.routes.ts](../frontend/src/app/app.routes.ts).

### 3.4. Cách 3: lần theo nút bấm xuống tới quy tắc

Ví dụ muốn biết **bấm "Đặt hàng" thì chuyện gì xảy ra**:

| Bước | Làm gì | Bạn sẽ thấy |
|---|---|---|
| 1 | Mở [checkout-page.html](../frontend/src/app/features/checkout/checkout-page.html), tìm nút | Biểu mẫu có ghi `(ngSubmit)="place()"`, nghĩa là bấm nút sẽ chạy việc tên `place` |
| 2 | Mở [checkout-page.ts](../frontend/src/app/features/checkout/checkout-page.ts), tìm `place(` | Nó gom dữ liệu rồi gọi `orders.checkout(...)` |
| 3 | `Ctrl + bấm` vào `checkout`, tới [order.service.ts](../frontend/src/app/core/services/order.service.ts) | Gửi tới địa chỉ `/checkout` (đầy đủ là `/api/checkout`) |
| 4 | Tìm `/api/checkout` trong `backend/` | [CheckoutController.java](../backend/src/main/java/vn/haqua/shop/controller/CheckoutController.java) gọi `placeOrder` |
| 5 | `Ctrl + bấm` vào `placeOrder` | [OrderService.java](../backend/src/main/java/vn/haqua/shop/service/OrderService.java): toàn bộ quy tắc đặt hàng |

Cách đọc ký hiệu:

- Trong `.html`: `(click)="abc()"` hoặc `(ngSubmit)="abc()"` nghĩa là "khi bấm thì chạy `abc`".
- Trong `.ts`: `/** ... */` và `//` là **ghi chú tiếng Việt**. Hãy đọc chúng trước.
- Trong backend: `@RequestMapping("/api/cart")` ở đầu file cộng với `@PostMapping("/items")` trên từng việc tạo thành địa chỉ `/api/cart/items`. Vì vậy, nếu tìm cả địa chỉ không ra, hãy tìm phần đầu (`/api/cart`).
- `UC08`, `UC09`… là mã chức năng trong tài liệu nghiệp vụ. Tìm `UC08` sẽ ra code của chức năng đó (nhiều chức năng có gắn mã, không phải tất cả).

### 3.5. Cách 4: nhìn yêu cầu đang chạy trên trình duyệt

1. Trên trang web, nhấn `F12`, chọn tab **Network** (Mạng), chọn lọc **Fetch/XHR**.
2. Bấm nút bạn quan tâm.
3. Một dòng mới hiện ra, ví dụ `items` với địa chỉ `/api/cart/items`.
4. Lấy phần đầu địa chỉ đó đi tìm trong `backend/`.

Số bên cạnh cho biết kết quả: `200`/`201`/`204` là thành công; `400`/`422` là dữ liệu chưa hợp lệ; `401` là chưa đăng nhập; `403` là không đủ quyền; `404` là không tìm thấy; `409` là xung đột (ví dụ hết hàng); `429` là thao tác quá nhanh; `500` là lỗi hệ thống.

---

## 4. Bảng tra màn hình → file

### 4.1. Trang bán hàng

| Địa chỉ | Màn hình | Giao diện (`features/`) | Quy tắc ở backend (`service/`) |
|---|---|---|---|
| `/` | Trang chủ | [home/](../frontend/src/app/features/home/) | `ProductService`, `BannerService`, `PostService`, `CategoryService` |
| `/san-pham` | Danh sách, lọc, tìm | [product-list.ts](../frontend/src/app/features/catalog/product-list.ts) | `ProductService` |
| `/san-pham/ten-san-pham` | Chi tiết sản phẩm, đánh giá | [product-detail.ts](../frontend/src/app/features/catalog/product-detail.ts) | `ProductService`, `ReviewService` |
| `/gio-hang` | Giỏ hàng | [cart/](../frontend/src/app/features/cart/) | `CartService`, `CouponService` |
| `/thanh-toan` | Đặt hàng | [checkout/](../frontend/src/app/features/checkout/) | `OrderService`, `PaymentService` |
| `/tra-cuu-don-hang` | Tra cứu đơn | [orders/](../frontend/src/app/features/orders/) | `OrderService` |
| `/dang-nhap`, `/dang-ky` | Đăng nhập, đăng ký | [auth/](../frontend/src/app/features/auth/) | `AuthService` |
| `/tai-khoan` | Hồ sơ, mật khẩu, địa chỉ (cần đăng nhập) | [account/](../frontend/src/app/features/account/) | `AccountService` |
| (góc màn hình) | Khung chat | [chat/](../frontend/src/app/features/chat/) | `ChatbotService` và thư mục `service/chat/` |

Thành phần dùng chung: [đầu trang](../frontend/src/app/layout/site-header.html), [chân trang](../frontend/src/app/layout/site-footer.ts), [thẻ sản phẩm](../frontend/src/app/shared/components/product-card.ts).

### 4.2. Trang quản trị (file nằm trong [features/admin/](../frontend/src/app/features/admin/))

| Địa chỉ | Màn hình | Ai vào được | File giao diện | Backend |
|---|---|---|---|---|
| `/admin` | Tổng quan | Quản trị viên | `dashboard` | `DashboardService` |
| `/admin/don-hang` | Đơn hàng | Nhân viên, Quản trị viên | `admin-orders`, `order-view`, `admin-order-detail` | `OrderService` |
| `/admin/san-pham` | Sản phẩm & SEO | Quản trị viên | `admin-products`, `product-editor`, `admin-product-detail` | `AdminProductService`, `SeoService` |
| `/admin/danh-muc` | Danh mục | Quản trị viên | `admin-categories` | `CategoryService` |
| `/admin/thuong-hieu` | Thương hiệu | Quản trị viên | `admin-brands` | `BrandService` |
| `/admin/banner` | Banner trang chủ | Quản trị viên | `admin-banners` | `BannerService` |
| `/admin/khuyen-mai` | Khuyến mãi | Quản trị viên | `admin-coupons` | `CouponService` |
| `/admin/khach-hang` | Khách hàng | Quản trị viên | `admin-customers` | `CustomerAdminController` (không có service riêng) |
| `/admin/chatbot` | Chatbot AI | Nhân viên, Quản trị viên (phần cấu hình chỉ Quản trị viên) | `admin-chatbot` | `ChatbotService` |

---

## 5. Luồng đi của từng chức năng

Ký hiệu: 🖥️ giao diện · ⚙️ backend.

### 5.1. Xem và tìm sản phẩm

```
Khách mở /san-pham, gõ từ khóa hoặc chọn bộ lọc
  🖥️ product-list  →  catalog.service (products)
  ⚙️ GET /api/products  →  ProductController  →  ProductService.search
  ⚙️ ProductSpecifications ghép điều kiện lọc và sắp xếp  →  ProductRepository
  🖥️ Hiện lưới thẻ sản phẩm
```

- Khách chỉ thấy sản phẩm **Đang bán** hoặc **Hết hàng**, thuộc danh mục đang hiển thị.
- Gõ ở ô tìm kiếm đầu trang sẽ hiện tối đa 6 gợi ý (`/api/products/suggest`).
- Xem chi tiết đi qua `ProductService.detail`, kèm tối đa 4 sản phẩm liên quan. Nếu đường dẫn sản phẩm đã đổi, hệ thống nhớ đường dẫn cũ để chuyển hướng.

File chính: [ProductService.java](../backend/src/main/java/vn/haqua/shop/service/ProductService.java), [ProductSpecifications.java](../backend/src/main/java/vn/haqua/shop/repository/ProductSpecifications.java).

### 5.2. Giỏ hàng và mã giảm giá

```
Khách bấm "Thêm vào giỏ"
  🖥️ product-detail / product-card  →  cart.service (add)
  ⚙️ POST /api/cart/items  →  CartController  →  CartService.addItem
        ├─ sản phẩm còn được bán không?
        ├─ số lượng có vượt tồn kho không?  (vượt → báo "Chỉ còn N sản phẩm")
        └─ lưu và tính lại tổng tiền
  🖥️ Cập nhật số trên biểu tượng giỏ, hiện thông báo
```

- **Khách chưa đăng nhập** vẫn có giỏ, được nhận ra bằng một "mã vé giỏ hàng". File [api.interceptor.ts](../frontend/src/app/core/interceptors/api.interceptor.ts) tự gắn mã này vào các yêu cầu cần thiết.
- Khi đăng nhập hoặc đăng ký, giỏ tạm được **gộp** vào giỏ tài khoản (`mergeGuestCart`).
- Nút **Mua ngay** thêm vào giỏ rồi chuyển thẳng sang trang thanh toán.
- Mã giảm giá được kiểm tra ở `CouponService.validate`. Nếu giỏ thay đổi làm mã hết đủ điều kiện, mã tự được gỡ và có thông báo.
- Sản phẩm thuộc danh mục đang ẩn vẫn nằm trong giỏ nhưng không hiện và không tính tiền.

File chính: [CartService.java](../backend/src/main/java/vn/haqua/shop/service/CartService.java).

### 5.3. Đăng ký, đăng nhập và phân quyền

```
Khách nhập email hoặc SĐT + mật khẩu
  🖥️ auth-pages  →  auth.service (login)
  ⚙️ POST /api/auth/login  →  AuthService.login
        ├─ tài khoản có bị khóa không?
        ├─ mật khẩu đúng không?  (sai 5 lần → tạm khóa 15 phút)
        ├─ gộp giỏ hàng tạm
        └─ cấp "thẻ ra vào" (token)
  🖥️ Khách hàng về trang trước đó; nhân viên và quản trị viên vào khu quản trị
```

- "Thẻ ra vào" được gửi kèm mỗi yêu cầu. Khi thẻ ngắn hạn hết hạn, hệ thống tự xin thẻ mới.
- Có 3 vai trò: **Khách hàng**, **Nhân viên** (đơn hàng, chatbot), **Quản trị viên** (toàn quyền).
- Quyền được kiểm tra ở 2 nơi: [auth.guard.ts](../frontend/src/app/core/guards/auth.guard.ts) chặn mở trang; [SecurityConfig.java](../backend/src/main/java/vn/haqua/shop/config/SecurityConfig.java) cùng dòng `@PreAuthorize` trong controller chặn thật ở backend.

### 5.4. Đặt hàng (luồng quan trọng nhất)

```
Khách điền thông tin rồi bấm "Đặt hàng"
  🖥️ checkout-page: place()  kiểm tra các ô bắt buộc  →  order.service (checkout)
  ⚙️ POST /api/checkout  →  CheckoutController  →  OrderService.placeOrder
        1. Lấy các món được chọn trong giỏ (không có món nào → báo lỗi)
        2. Kiểm tra: giao 2 giờ chỉ cho Hà Nội, TP.HCM; trả góp phải chọn kỳ hạn
        3. Tạo mã đơn dạng HQ-yymmdd-XXXX
        4. Trừ tồn kho từng món (hết hàng → hủy cả lần đặt)
        5. Kiểm tra lại mã giảm giá, trừ một lượt dùng
        6. Tổng = tiền hàng − giảm giá + phí giao; tính điểm thưởng
        7. Lưu đơn ở trạng thái "Chờ xác nhận"
        8. Nếu trả online: tạo giao dịch thanh toán
        9. Xóa các món đã mua khỏi giỏ
       10. Rung chuông "đã đặt hàng" → NotificationService
  🖥️ Hiện "Đặt hàng thành công!" hoặc chuyển sang cổng thanh toán
```

Các bước 1–9 là **một khối thống nhất**: một bước lỗi thì không bước nào được lưu.

> **Lưu ý:** hiện `NotificationService` chỉ ghi vào nhật ký hệ thống, **chưa gửi SMS hay email thật**.

File chính: [OrderService.java](../backend/src/main/java/vn/haqua/shop/service/OrderService.java), [ShippingFeeCalculator.java](../backend/src/main/java/vn/haqua/shop/service/ShippingFeeCalculator.java).

### 5.5. Thanh toán

| Cách trả | Chuyện gì xảy ra |
|---|---|
| COD (trả khi nhận) | Không tạo giao dịch. Đơn được đánh dấu đã trả khi **Hoàn tất** |
| QR chuyển khoản | Hiện thông tin QR, chờ cổng thanh toán báo về |
| Thẻ, ví điện tử, trả góp | Chuyển sang trang của cổng thanh toán |

```
SePay báo "đã nhận tiền chuyển khoản"
  ⚙️ POST /api/payments/sepay/webhook  →  SepayWebhookService.handle
        ├─ kiểm tra chữ ký (chống giả mạo)
        ├─ tìm đơn theo nội dung chuyển khoản, kiểm tra số tiền đủ
        ├─ báo trùng lần hai thì bỏ qua
        └─ rung chuông "đã thanh toán"  →  OrderService.onPaymentSucceeded
              → đơn thành "Đã thanh toán" và "Đã xác nhận"
```

- Đơn QR không nhận được tiền sau **40 phút** (mã QR hết hạn sau 30 phút, chờ thêm 10 phút) sẽ **tự hủy** (hệ thống kiểm tra mỗi phút).

> **Lưu ý:** chuyển khoản QR dùng SePay (xem README, đang ở chế độ thử nghiệm); ví điện tử, thẻ và trả góp vẫn là **bản giả lập** ([MockPaymentGatewayClient.java](../backend/src/main/java/vn/haqua/shop/client/MockPaymentGatewayClient.java)).

### 5.6. Vòng đời đơn hàng (nhân viên xử lý)

```
Chờ xác nhận → Đã xác nhận → Đang đóng gói → Đang giao → Hoàn tất
      └──────────────┴──────────────┘
          có thể "Đã hủy"
```

| Đơn đang ở | Nút nhân viên bấm |
|---|---|
| Chờ xác nhận | Xác nhận đơn |
| Đã xác nhận | Bắt đầu đóng gói |
| Đang đóng gói | Giao cho vận chuyển |
| Đang giao | Xác nhận đã giao |

```
Nhân viên bấm nút
  🖥️ order-view: advance()  →  admin-api.service (advanceOrder)
  ⚙️ POST /api/admin/orders/{id}/advance  →  OrderService.advance
        └─ nếu thành Hoàn tất: đánh dấu đã trả (đơn COD), cộng điểm cho thành viên, cộng số đã bán
```

**Khi hủy đơn** (`doCancel`): hoàn lại tồn kho, hoàn lượt mã giảm giá; đơn đã trả online được đánh dấu **hoàn tiền** (việc chuyển tiền trả lại chưa được tự động hóa).

Nếu hai người cùng xử lý một đơn, hệ thống phát hiện xung đột và giao diện tải lại đơn.

| Muốn xem | File |
|---|---|
| Thứ tự trạng thái, trạng thái nào được hủy | [OrderStatus.java](../backend/src/main/java/vn/haqua/shop/enums/OrderStatus.java) |
| Chữ trên nút xử lý | [OrderMapper.java](../backend/src/main/java/vn/haqua/shop/mapper/OrderMapper.java) |
| Tên trạng thái tiếng Việt | [order-status.ts](../frontend/src/app/shared/utils/order-status.ts) |
| Thanh tiến trình 5 bước | [order-timeline.ts](../frontend/src/app/shared/components/order-timeline.ts) |

### 5.7. Khách tra cứu và tự hủy đơn

```
Khách nhập mã đơn + số điện thoại, bấm "Tra cứu"
  🖥️ order-lookup: search()  →  order.service (lookup)
  ⚙️ GET /api/orders/lookup  →  OrderController (tối đa 10 lần/phút)  →  OrderService.lookup
  🖥️ Hiện trạng thái, thanh tiến trình, các món
```

- Thành viên đã đăng nhập xem đơn của mình không cần số điện thoại, và có danh sách đơn đã đặt.
- Số điện thoại và địa chỉ trả về được **che bớt** để bảo vệ thông tin.
- Khách chỉ tự hủy được khi đơn còn **Chờ xác nhận**.

### 5.8. Đánh giá sản phẩm

```
🖥️ product-detail: submitReview()  →  POST /api/products/{id}/reviews
⚙️ ReviewController  →  ReviewService.create
```

Phải đăng nhập và đã có đơn **Hoàn tất** chứa sản phẩm đó. Đánh giá lần nữa sẽ **sửa** đánh giá cũ. Sau đó điểm sao trung bình được tính lại.

### 5.9. Chatbot AI

```
Khách gửi tin nhắn
  🖥️ chat-widget: send()  →  chat.service  →  POST /api/chat/messages
  ⚙️ ChatbotService.send. Xét lần lượt, gặp trường hợp nào thì dừng ở đó:
        1. Chatbot đang tắt?                      → trả câu thông báo tạm tắt
        2. Đang chờ hoặc đang được nhân viên xử lý? → AI im lặng
        3. Khách đòi gặp người, hoặc khớp quy tắc chuyển giao? → chuyển nhân viên
        4. Khách hỏi đơn hàng? (nếu nguồn "Tra cứu đơn hàng" đang bật)
                                                  → tra cứu, cần mã đơn + SĐT
        5. Còn lại: gom thông tin sản phẩm, chính sách, FAQ
                    → gửi cho mô hình AI bên ngoài → lưu câu trả lời
  🖥️ Hiện câu trả lời kèm tối đa 3 thẻ sản phẩm
```

**Phía nhân viên** (`/admin/chatbot`): **tiếp quản** → trả lời → **trả lại cho AI** hoặc **đóng**. Phải tiếp quản trước mới trả lời được. Khi đang chờ hoặc đang nói chuyện với nhân viên, khung chat của khách kiểm tra tin mới mỗi **5 giây**.

Sản phẩm thêm vào giỏ từ khung chat làm đơn được ghi kênh **Chatbot AI**.

| Muốn xem | File |
|---|---|
| Thứ tự xử lý, lời dặn cho AI | [ChatbotService.java](../backend/src/main/java/vn/haqua/shop/service/ChatbotService.java) |
| AI được cung cấp thông tin gì | [KnowledgeRetriever.java](../backend/src/main/java/vn/haqua/shop/service/KnowledgeRetriever.java) |
| Cách hiểu câu hỏi và chọn sản phẩm gợi ý | [service/chat/](../backend/src/main/java/vn/haqua/shop/service/chat/) |
| Câu hỏi gợi ý sẵn trong khung chat | [chat-widget.ts](../frontend/src/app/features/chat/chat-widget.ts) (mục `quick`) |

Chatbot cần khóa `LLM_API_KEY` trong `backend/.env`. Thiếu khóa, các câu cần AI sẽ nhận lời xin lỗi và gợi ý gặp nhân viên.

### 5.10. Quản trị sản phẩm

```
Quản trị viên điền biểu mẫu sản phẩm
  🖥️ product-editor
        ├─ ảnh được nén rồi tải lên  →  /api/admin/uploads  (WebP/JPEG/PNG, tối đa 8 MB)
        ├─ đang gõ thì được chấm điểm SEO  →  /api/admin/seo/evaluate
        └─ bấm lưu: save()  →  admin-api.service (saveProduct)
  ⚙️ AdminProductController  →  AdminProductService.create / update
```

- **Lưu nháp** không đòi hỏi ảnh. **Đăng bán** cần ít nhất 1 ảnh, và giá bán không được cao hơn giá gốc.
- Sản phẩm không bị xóa hẳn mà được **Ẩn**, có thể hiện lại.
- Đổi đường dẫn sản phẩm thì đường dẫn cũ được ghi nhớ.

File chính: [AdminProductService.java](../backend/src/main/java/vn/haqua/shop/service/AdminProductService.java), [product-editor.ts](../frontend/src/app/features/admin/product-editor.ts).

### 5.11. Trang tổng quan và các mục quản trị khác

- **Tổng quan:** `/api/admin/dashboard` → `DashboardService.build`: doanh thu, số đơn, khách mới, tỉ lệ chuyển đổi, biểu đồ, sản phẩm bán chạy, hàng sắp hết. Xem theo 7, 14, 30 ngày hoặc khoảng tự chọn (tối đa 366 ngày), xuất được file CSV.
- **Danh mục, Thương hiệu, Banner, Khuyến mãi:** cùng một kiểu `màn hình admin-... → admin-api.service → /api/admin/... → Controller → Service`.
- **Khách hàng:** xem danh sách, khóa và mở khóa tài khoản khách.

---

## 6. "Tôi muốn đổi cái này thì sửa ở đâu?"

| Muốn đổi | Nơi cần xem |
|---|---|
| Chữ trên một màn hình | Tìm theo [Cách 1](#32-cách-1-tìm-theo-chữ-trên-màn-hình-dễ-nhất) |
| Màu chủ đạo | Đầu file [styles.scss](../frontend/src/styles.scss) (`--green-...`, `--accent`) |
| Menu đầu trang, chân trang | [site-header.html](../frontend/src/app/layout/site-header.html), [site-footer.ts](../frontend/src/app/layout/site-footer.ts) |
| Menu quản trị | [admin-layout.ts](../frontend/src/app/layout/admin-layout.ts) |
| Phí giao, mức miễn phí giao | **Nhiều nơi**, xem cảnh báo bên dưới |
| Thời gian chờ QR, ngưỡng hàng sắp hết, tỉ lệ điểm thưởng | [application.yml](../backend/src/main/resources/application.yml) (mục `shop`) hoặc biến `HAQUA_SHOP_...` trong `backend/.env` |
| Số lần đăng nhập sai, thời gian khóa | [AuthService.java](../backend/src/main/java/vn/haqua/shop/service/AuthService.java) (`MAX_FAILED`, `LOCK_TIME`) |
| Tên chatbot, giọng điệu, bật/tắt | Trang `/admin/chatbot`, **không cần sửa code** |
| Sản phẩm, giá, tồn kho, banner, mã giảm giá | Trang quản trị, **không cần sửa code** |

> ⚠️ **Cảnh báo về phí giao hàng:** số tiền được ghi ở nhiều chỗ, sửa một nơi là chưa đủ.
> - Tính tiền thật: cấu hình `shop` trong `application.yml` / `backend/.env`.
> - Số hiển thị được viết cứng ở: [checkout-page.ts](../frontend/src/app/features/checkout/checkout-page.ts) (mức 500.000, phí 30.000 và dòng mô tả), [cart-page.ts](../frontend/src/app/features/cart/cart-page.ts) (`freeShipThreshold`).
> - Câu chữ quảng cáo: [site-header.html](../frontend/src/app/layout/site-header.html), [product-detail.html](../frontend/src/app/features/catalog/product-detail.html), [product-list.html](../frontend/src/app/features/catalog/product-list.html).
> - Ngoài ra hãy tìm `500.000`, `500_000`, `30_000` trên toàn dự án để không bỏ sót (ví dụ nội dung chính sách trong dữ liệu chatbot).

---

## 7. Chạy thử trên máy

Cần cài sẵn JDK 21, Node và MySQL (nên nhờ lập trình viên cài lần đầu). Cấu hình kết nối đặt trong `backend/.env`, theo mẫu [.env.example](../backend/.env.example).

```bash
cd frontend && npm install && cd ..    # chỉ lần đầu
npm run dev                            # chạy cả hệ thống; Ctrl+C để tắt
```

Mở `http://localhost:4200`. Tài khoản mẫu, mã giảm giá mẫu và các tùy chọn khác xem trong [README.md](../README.md).

> **An toàn:** `backend/.env` chứa mật khẩu và khóa bí mật. Không gửi file này, không chụp màn hình, không dán vào chat hay email.

---

## 8. Từ điển thuật ngữ

| Từ | Nghĩa dễ hiểu |
|---|---|
| Frontend | Giao diện người dùng nhìn thấy |
| Backend | Phần xử lý phía sau |
| API, `/api/...` | Các "cửa giao dịch" giữa giao diện và backend |
| GET / POST / PUT / PATCH / DELETE | Xem / tạo hoặc thực hiện / cập nhật / sửa một phần / xóa |
| Database | Kho dữ liệu |
| Component | Một mảnh giao diện |
| Hàm (function, method) | Một công việc có tên, ví dụ `placeOrder` |
| Slug | Phần chữ trên địa chỉ, ví dụ `laptop-abc` |
| SKU | Mã quản lý của từng phiên bản sản phẩm |
| Variant (biến thể) | Phiên bản theo màu, dung lượng |
| Token | "Thẻ ra vào" sau khi đăng nhập |
| Webhook | Hệ thống bên ngoài chủ động gọi vào để báo tin |
| SEO | Tối ưu để Google dễ tìm thấy |
| Test (`backend/src/test/`) | Bài kiểm tra tự động |

---

## 9. Khi cần nhờ lập trình viên

Gửi kèm những thông tin sau sẽ giúp xử lý nhanh hơn:

1. **Địa chỉ trang** đang gặp vấn đề.
2. **Vai trò** đang dùng (khách, nhân viên, quản trị viên). Không gửi mật khẩu.
3. **Các bước** đã làm, theo thứ tự.
4. **Mong đợi** gì và **thực tế** thấy gì (kèm ảnh chụp, che thông tin cá nhân).
5. Nếu biết: dòng màu đỏ trong tab **Network** (địa chỉ và mã số). Không chép phần "Headers" vì có chứa thẻ đăng nhập.

---

*Tài liệu mô tả code tại thời điểm viết. Khi code thay đổi, hãy cập nhật các phần liên quan. Nếu tài liệu và code khác nhau, code là đúng.*
