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

Ký hiệu: 🖥️ giao diện · ⚙️ backend · 🗄️ lưu vào kho dữ liệu · 🤖 mô hình AI bên ngoài.

| Mục | Chức năng |
|---|---|
| [5.1](#51-xem-và-tìm-sản-phẩm) | Xem và tìm sản phẩm |
| [5.2](#52-giỏ-hàng-và-mã-giảm-giá) | Giỏ hàng và mã giảm giá |
| [5.3](#53-đăng-ký-đăng-nhập-và-phân-quyền) | Đăng ký, đăng nhập, phân quyền |
| [5.4](#54-đặt-hàng) | Đặt hàng |
| [5.5](#55-thanh-toán) | Thanh toán (COD, chuyển khoản QR qua SePay) |
| [5.6](#56-vòng-đời-đơn-hàng) | Vòng đời đơn hàng |
| [5.7](#57-khách-tra-cứu-và-tự-hủy-đơn) | Tra cứu và tự hủy đơn |
| [5.8](#58-đánh-giá-sản-phẩm) | Đánh giá sản phẩm |
| [5.9](#59-chatbot-ai) | **Chatbot AI (chi tiết nhất)** |
| [5.10](#510-tài-khoản-của-khách) | Tài khoản của khách |
| [5.11](#511-quản-trị-sản-phẩm) | Quản trị sản phẩm |
| [5.12](#512-các-mục-quản-trị-khác) | Tổng quan và các mục quản trị khác |

### 5.1. Xem và tìm sản phẩm

```
Khách mở /san-pham, gõ từ khóa hoặc chọn bộ lọc
  🖥️ product-list  →  catalog.service
  ⚙️ GET /api/products  →  ProductController  →  ProductService.search
        ├─ ProductSpecifications ghép điều kiện lọc, bỏ danh mục đang ẩn
        ├─ sắp xếp (phổ biến, giá tăng/giảm, đánh giá, mới nhất)
        ├─ chia trang (tối đa 48 sản phẩm một trang)
        └─ đếm số sản phẩm theo từng danh mục cho cột lọc
  🖥️ Hiện lưới thẻ sản phẩm
```

**Gợi ý khi đang gõ** (ô tìm kiếm đầu trang): `GET /api/products/suggest` trả tối đa 6 gợi ý.

**Xem chi tiết một sản phẩm:**

```
Khách mở /san-pham/ten-san-pham
  ⚙️ ProductService.detail
        ├─ tìm thấy và đang được bán  → trả thông tin + tối đa 4 sản phẩm cùng danh mục
        ├─ đường dẫn này là đường dẫn CŨ → báo đường dẫn mới để chuyển hướng
        └─ còn lại → "Không tìm thấy sản phẩm"
```

- Khách chỉ thấy sản phẩm **Đang bán** hoặc **Hết hàng** thuộc danh mục đang hiển thị.
- Trang chủ, danh sách và chi tiết được dựng sẵn trên máy chủ (SSR) để Google đọc được.

File chính: [ProductService.java](../backend/src/main/java/vn/haqua/shop/service/ProductService.java), [ProductSpecifications.java](../backend/src/main/java/vn/haqua/shop/repository/ProductSpecifications.java).

### 5.2. Giỏ hàng và mã giảm giá

```
Khách bấm "Thêm vào giỏ"
  🖥️ product-detail / product-card  →  cart.service (add)
  ⚙️ POST /api/cart/items  →  CartService.addItem
        ├─ sản phẩm còn được bán không?           (không → "Sản phẩm không tồn tại")
        ├─ số đã có + số thêm có vượt tồn kho?    (vượt → "Chỉ còn N sản phẩm")
        ├─ 🗄️ lưu dòng trong giỏ
        └─ tính lại toàn bộ tổng tiền
  🖥️ Cập nhật số trên biểu tượng giỏ, hiện thông báo
```

**Giỏ của khách chưa đăng nhập:** backend cấp một "mã vé giỏ hàng", trình duyệt giữ lại và [api.interceptor.ts](../frontend/src/app/core/interceptors/api.interceptor.ts) gắn kèm vào các yêu cầu về giỏ, đặt hàng và thêm từ khung chat.

**Khi đăng nhập hoặc đăng ký**, giỏ tạm được gộp vào giỏ tài khoản (`mergeGuestCart`). Món trùng thì cộng số lượng, không vượt tồn kho. Giỏ tạm bị xóa.

**Trong trang giỏ hàng** khách có thể: đổi số lượng (đặt 0 là xóa), tích chọn món để mua, "để dành mua sau", xóa từng món hoặc xóa các món đã chọn.

**Mã giảm giá:**

```
Khách nhập mã, bấm áp dụng
  ⚙️ POST /api/cart/coupon  →  CouponService.validate  →  Coupon.assertApplicable
        Kiểm tra lần lượt: mã có tồn tại → đã tới ngày → chưa hết hạn
        → còn lượt dùng → giỏ đạt giá trị tối thiểu
```

- Giảm theo phần trăm được làm tròn tới 1.000₫; có thể có mức giảm tối đa.
- Giỏ thay đổi làm mã hết đủ điều kiện thì mã **tự bị gỡ**, kèm thông báo.
- Phí giao trong giỏ tính theo giao tiêu chuẩn, miễn phí khi **tiền hàng** (chưa trừ mã) đạt ngưỡng.
- Món thuộc danh mục đang ẩn vẫn nằm trong giỏ nhưng không hiện, không tính tiền.

File chính: [CartService.java](../backend/src/main/java/vn/haqua/shop/service/CartService.java), [Coupon.java](../backend/src/main/java/vn/haqua/shop/entity/Coupon.java).

### 5.3. Đăng ký, đăng nhập và phân quyền

**Đăng ký:**

```
🖥️ auth-pages  →  POST /api/auth/register  →  AuthService.register
   ├─ email hoặc SĐT đã dùng? → báo lỗi
   ├─ 🗄️ tạo tài khoản Khách hàng (mật khẩu được mã hóa một chiều)
   ├─ gộp giỏ tạm
   └─ cấp token, đăng nhập luôn
```

**Đăng nhập** (bằng email hoặc số điện thoại):

```
POST /api/auth/login  →  AuthService.login
   ├─ không có tài khoản          → từ chối
   ├─ tài khoản bị quản trị khóa  → từ chối
   ├─ đang bị tạm khóa            → "Đăng nhập tạm khóa"
   ├─ sai mật khẩu                → đếm; đủ 5 lần thì tạm khóa 15 phút
   └─ đúng → xóa bộ đếm, gộp giỏ, cấp token
```

**Token ("thẻ ra vào") và việc gia hạn:**

```
Mỗi yêu cầu gửi kèm thẻ ngắn hạn (mặc định 15 phút)
   └─ backend trả 401 (thẻ hết hạn)
        → interceptor tự dùng thẻ dài hạn (mặc định 7 ngày) xin thẻ mới (POST /api/auth/refresh)
        → được: gửi lại yêu cầu, người dùng không nhận ra gì
        → không được: xóa phiên, tiếp tục như khách vãng lai
```

**Ba vai trò:**

| Vai trò | Được làm |
|---|---|
| Khách hàng | Mua hàng, xem đơn, đánh giá, sửa hồ sơ |
| Nhân viên | Thêm: đơn hàng, hội thoại chatbot |
| Quản trị viên | Toàn quyền |

Quyền được kiểm tra ở 2 nơi: [auth.guard.ts](../frontend/src/app/core/guards/auth.guard.ts) chặn mở trang; [SecurityConfig.java](../backend/src/main/java/vn/haqua/shop/config/SecurityConfig.java) cùng dòng `@PreAuthorize` trong controller chặn thật ở backend.

> **Lưu ý:** đăng xuất chỉ xóa thẻ trên trình duyệt. Backend không thu hồi thẻ đã cấp.

### 5.4. Đặt hàng

```
Khách điền thông tin rồi bấm "Đặt hàng"
  🖥️ checkout-page: place()  kiểm tra ô bắt buộc, SĐT 10 số
  ⚙️ POST /api/checkout  →  OrderService.placeOrder
        1. Lấy các món được chọn trong giỏ           (không có → báo lỗi)
        2. Kiểm tra: giao 2 giờ chỉ Hà Nội, TP.HCM
                     trả góp phải chọn kỳ hạn
                     chuyển khoản QR phải đã cấu hình SePay
        3. Tạo mã đơn dạng HQ-yymmdd-XXXX
        4. Giữ hàng: trừ tồn kho từng món            (hết hàng → hủy cả lần đặt)
        5. Kiểm tra lại mã giảm giá, trừ một lượt dùng
        6. Tổng = tiền hàng − giảm giá + phí giao; tính điểm thưởng
        7. 🗄️ Lưu đơn "Chờ xác nhận", "Chưa thanh toán"
        8. Nếu trả online: tạo giao dịch thanh toán
        9. Xóa món đã mua khỏi giỏ, gỡ mã giảm giá
       10. Rung chuông "đã đặt hàng" → NotificationService
  🖥️ Hiện "Đặt hàng thành công!" (kèm mã QR nếu chuyển khoản)
```

- Các bước 1–9 là **một khối thống nhất**: một bước lỗi thì không bước nào được lưu.
- Hai người cùng mua món cuối cùng: chỉ một người thành công.
- Đơn ghi kênh **Chatbot AI** nếu giỏ từng được thêm hàng từ khung chat.

> **Lưu ý:** `NotificationService` chỉ ghi vào nhật ký hệ thống, **chưa gửi SMS hay email thật**.

File chính: [OrderService.java](../backend/src/main/java/vn/haqua/shop/service/OrderService.java), [ShippingFeeCalculator.java](../backend/src/main/java/vn/haqua/shop/service/ShippingFeeCalculator.java).

### 5.5. Thanh toán

| Cách trả | Chuyện gì xảy ra |
|---|---|
| COD (trả khi nhận) | Không tạo giao dịch. Đơn được đánh dấu đã trả khi **Hoàn tất** |
| Chuyển khoản QR | Hiện mã VietQR, SePay báo về khi nhận tiền (đang ở chế độ thử nghiệm) |
| Thẻ, ví điện tử, trả góp | **Bản giả lập**: chuyển tới một địa chỉ ví dụ, không thu tiền |

**Luồng chuyển khoản QR:**

```
① Đặt đơn QR
   ⚙️ SepayQrService.forOrder: dựng ảnh QR gồm ngân hàng, số tài khoản,
      số tiền, nội dung (mã đơn bỏ gạch, ví dụ HQ261204ABCD)
② 🖥️ sepay-qr: hiện QR, đếm ngược 30 phút, hỏi trạng thái mỗi 5 giây
      GET /api/orders/payment-status
③ SePay nhận được tiền (hoặc bạn bấm "Mô phỏng giao dịch")
      → POST /api/payments/sepay/webhook   (khi chạy máy cá nhân: đi qua SePay CLI)
④ ⚙️ PaymentWebhookController kiểm tra chữ ký      (sai → từ chối 401)
⑤ ⚙️ SepayWebhookService.handle, xét theo thứ tự:
      giao dịch này đã xử lý rồi?          → bỏ qua
      không phải tiền vào / sai tài khoản? → IGNORED
      không tìm ra đơn QR?                 → UNMATCHED
      đơn đã hủy?                          → LATE
      đơn đã trả rồi?                      → DUPLICATE
      chuyển thiếu?                        → UNDERPAID
      còn lại                              → MATCHED
      🗄️ mọi trường hợp đều ghi vào bảng sepay_transactions
⑥ MATCHED → rung chuông "đã thanh toán" → OrderService.onPaymentSucceeded
      → đơn "Đã thanh toán" và "Đã xác nhận"
⑦ 🖥️ Lần hỏi kế tiếp thấy đã trả → "✓ Đã nhận thanh toán"
```

- Lỗi khi xử lý ở bước ⑤ trả mã 503 để SePay gửi lại.
- Mã QR hết hạn sau 30 phút; đơn chưa trả bị **tự hủy sau 40 phút**.
- Lỡ đóng trang: trang tra cứu đơn hiện lại mã QR khi đơn còn chờ và mã còn hạn.
- Khoản thiếu, trùng, trễ, không khớp phải xử lý tay.

Cài đặt, chạy thử, xử lý lỗi: [HUONG-DAN-SEPAY.md](HUONG-DAN-SEPAY.md).

File chính: [SepayWebhookService.java](../backend/src/main/java/vn/haqua/shop/service/SepayWebhookService.java), [SepayQrService.java](../backend/src/main/java/vn/haqua/shop/service/SepayQrService.java), [sepay-qr.ts](../frontend/src/app/shared/components/sepay-qr.ts).

### 5.6. Vòng đời đơn hàng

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
        ├─ chuyển sang bước kế tiếp, 🗄️ ghi vào lịch sử đơn
        └─ nếu thành Hoàn tất: đánh dấu đã trả (đơn COD), cộng điểm cho thành viên, cộng số đã bán
```

**Khi hủy đơn** (`doCancel`): hoàn lại tồn kho, hoàn lượt mã giảm giá; đơn đã trả online được đánh dấu **hoàn tiền** (việc chuyển trả tiền chưa tự động).

Hai người cùng xử lý một đơn thì hệ thống phát hiện xung đột và giao diện tải lại đơn.

Trang `/admin/don-hang` lọc theo nhóm (chờ xác nhận, đang xử lý, đang giao, hoàn tất, đã hủy), tìm theo mã, tên, SĐT; xuất CSV tối đa 100 đơn.

| Muốn xem | File |
|---|---|
| Thứ tự trạng thái, trạng thái nào được hủy | [OrderStatus.java](../backend/src/main/java/vn/haqua/shop/enums/OrderStatus.java) |
| Chữ trên nút xử lý | [OrderMapper.java](../backend/src/main/java/vn/haqua/shop/mapper/OrderMapper.java) |
| Tên trạng thái tiếng Việt | [order-status.ts](../frontend/src/app/shared/utils/order-status.ts) |
| Thanh tiến trình 5 bước | [order-timeline.ts](../frontend/src/app/shared/components/order-timeline.ts) |

### 5.7. Khách tra cứu và tự hủy đơn

```
Khách nhập mã đơn + số điện thoại, bấm "Tra cứu"
  🖥️ order-lookup: search()
  ⚙️ GET /api/orders/lookup  →  OrderController (tối đa 10 lần/phút/địa chỉ mạng)
        →  OrderService.lookup: phải là chủ đơn (đã đăng nhập) hoặc đúng SĐT đặt hàng
  🖥️ Hiện trạng thái, thanh tiến trình, các món
```

- Thành viên đã đăng nhập không cần số điện thoại, và có danh sách đơn đã đặt.
- Số điện thoại và địa chỉ trả về được **che bớt**.
- Khách chỉ tự hủy được khi đơn còn **Chờ xác nhận**.

### 5.8. Đánh giá sản phẩm

```
🖥️ product-detail: submitReview()  →  POST /api/products/{id}/reviews   (phải đăng nhập)
⚙️ ReviewService.create
      ├─ có đơn "Hoàn tất" chứa sản phẩm này không?  (không → "Chỉ khách đã mua mới đánh giá được")
      ├─ đã đánh giá trước đó → SỬA đánh giá cũ
      └─ 🗄️ lưu, tính lại điểm sao trung bình và số lượt
```

### 5.9. Chatbot AI

#### 5.9.1. Bức tranh chung

```
┌─ Trình duyệt khách ─┐      ┌──────── Backend ────────┐      ┌─ Bên ngoài ─┐
│ chat-widget         │ ───▶ │ ChatController          │      │             │
│ (nút "Hỏi AI")      │      │  └ ChatbotService       │ ───▶ │ 🤖 Mô hình  │
│                     │ ◀─── │      ├ KnowledgeRetriever│ ◀─── │    AI       │
└─────────────────────┘      │      │   └ service/chat/ │      └─────────────┘
┌─ Trang quản trị ────┐      │      └ 🗄️ hội thoại,     │
│ admin-chatbot       │ ◀──▶ │          tin nhắn, cấu hình
└─────────────────────┘      └─────────────────────────┘
```

Điểm quan trọng: **backend tự chọn sản phẩm bằng quy tắc**, mô hình AI chỉ viết câu trả lời từ dữ liệu được đưa cho. AI không tự truy cập kho.

#### 5.9.2. Mở khung chat

```
Khách bấm "Hỏi AI"
  🖥️ chat-widget: toggle()  →  chat.service.open()  (gửi "mã phiên chat" nếu trình duyệt đã có)
  ⚙️ GET /api/chat  →  ChatbotService.open
        ├─ đã có hội thoại với mã này → trả lại toàn bộ tin nhắn cũ
        └─ chưa có → 🗄️ tạo hội thoại (trạng thái AI) + lời chào đầu tiên
  🖥️ Lưu mã phiên; nếu mới chỉ có lời chào thì hiện 4 câu hỏi gợi ý
```

Nút **↻** xóa mã phiên và bắt đầu hội thoại mới.

#### 5.9.3. Khi khách gửi một tin nhắn

`POST /api/chat/messages` → [ChatbotService.send](../backend/src/main/java/vn/haqua/shop/service/ChatbotService.java). Tin nhắn dài tối đa 1.000 ký tự. Backend làm **3 chặng**, để lúc chờ AI (có thể vài giây) không giữ kết nối với kho dữ liệu:

```
CHẶNG 1: lưu tin và quyết định (prepare)
   🗄️ lưu tin của khách (hội thoại đã đóng thì mở lại cho AI)
   Xét lần lượt, gặp điều kiện nào thì trả lời ngay và DỪNG:

   ① Chatbot đang tắt?
        có → "Trợ lý AI đang tạm tắt…"
   ② Đang chờ nhân viên hoặc nhân viên đang xử lý?
        có → AI im lặng
   ③ Khách đòi gặp người ("gặp nhân viên", "người thật", "tư vấn viên")
      hoặc khớp quy tắc chuyển giao?
        có → chuyển sang "Chờ nhân viên"
   ④ Hỏi về đơn hàng? (xem 5.9.4)
        có → trả lời từ dữ liệu đơn, KHÔNG gọi AI
   ⑤ Còn lại → gom dữ liệu cho AI (xem 5.9.5 và 5.9.6)

CHẶNG 2: gọi 🤖 mô hình AI (askLlm)
        lỗi, quá thời gian hoặc thiếu khóa → dùng câu xin lỗi

CHẶNG 3: 🗄️ lưu câu trả lời + dòng "AI có thể nhầm lẫn…" + mã các sản phẩm gợi ý

🖥️ Hiện câu trả lời và tối đa 3 thẻ sản phẩm
```

Chuyển câu hỏi để so khớp ở ③ và ④ được **bỏ dấu**, nên khách gõ không dấu vẫn hiểu.

**Quy tắc chuyển giao** (chọn ở trang quản trị):

| Lựa chọn | Thực tế code làm gì |
|---|---|
| Khách yêu cầu hoặc AI không chắc chắn | Chỉ chuyển khi khách yêu cầu. **Phần "AI không chắc chắn" chưa được code** |
| Chỉ khi khách yêu cầu | Như trên |
| Đơn hàng trên 30 triệu | Thêm: câu có số từ 30 trở lên kèm "tr" hoặc "triệu". Cả câu như "laptop dưới 35 triệu" cũng bị chuyển |

#### 5.9.4. Nhánh tra cứu đơn hàng

Chỉ chạy khi nguồn kiến thức "Tra cứu đơn hàng" đang bật.

```
Câu có "đơn hàng", "tra cứu" hoặc một mã đơn?
  ├─ không → đi tiếp nhánh AI
  └─ có
       ├─ thiếu mã đơn (HQ-yymmdd-XXXX, có gạch) hoặc SĐT (10 số, bắt đầu 0)
       │     trong CÙNG tin nhắn → hỏi xin cả hai
       ├─ có đủ và khớp → trả trạng thái đơn, trạng thái thanh toán, tổng tiền
       └─ không khớp → "Không tìm thấy đơn hàng khớp…"
```

> **Hạn chế:** trạng thái hiện bằng mã tiếng Anh (`PENDING`, `UNPAID`). Nhánh này không giới hạn số lần thử, khác với trang tra cứu.

#### 5.9.5. Hiểu khách muốn mua gì

Phần này nằm trong [service/chat/](../backend/src/main/java/vn/haqua/shop/service/chat/), chạy bằng quy tắc, **không dùng AI**. Backend đọc lại **8 câu gần nhất** của khách.

**Mỗi câu được tách thành các điều kiện** ([ChatIntentParser](../backend/src/main/java/vn/haqua/shop/service/chat/ChatIntentParser.java)):

| Điều kiện | Ví dụ từ khóa |
|---|---|
| Loại sản phẩm | "laptop", "máy tính", "macbook" · "điện thoại", "iphone" · "tai nghe", "airpods" |
| Hãng | tên hãng đang có hàng; "macbook", "iphone", "airpods" ngầm là Apple |
| Giá (phải có đơn vị "triệu", "tr", "củ") | "dưới 30 triệu" → tối đa 30tr · "trên 20tr" → từ 20tr · "15-20 triệu" → khoảng · "tầm 20 triệu" → 16 đến 23tr · "20 triệu" → tối đa 20tr |
| Nhu cầu | đồ họa (thiết kế, render, photoshop…) · chơi game · văn phòng, học tập |
| Tính năng tai nghe | chống ồn, không dây, có dây, true wireless, choàng đầu, nhét tai |
| Dòng máy | từ trùng với tên sản phẩm đang bán, ví dụ "vivobook" |
| Thứ tự mong muốn | "rẻ nhất" · "mạnh nhất", "cao cấp nhất", "đắt nhất" |

**Ghép các câu thành một yêu cầu** ([ChatIntent.then](../backend/src/main/java/vn/haqua/shop/service/chat/ChatIntent.java)):

- Câu **có nêu loại sản phẩm** là yêu cầu mới: bỏ hết điều kiện cũ.
- Câu **chỉ bổ sung** thì giữ điều kiện cũ.
- Nhắc hãng hoặc dòng máy mới thì thay hãng và dòng máy cũ.
- Chỉ nói nhu cầu thì hiểu là máy tính; chỉ nói tính năng thì hiểu là tai nghe.

Ví dụ một cuộc trò chuyện:

| Khách nói | Backend đang hiểu |
|---|---|
| "Tư vấn laptop đồ họa" | máy tính · đồ họa |
| "dưới 30 triệu thôi" | máy tính · đồ họa · tối đa 30tr |
| "còn lenovo thì sao" | máy tính · đồ họa · tối đa 30tr · Lenovo |
| "tai nghe chống ồn" | **làm lại:** tai nghe · chống ồn |

#### 5.9.6. Chọn sản phẩm và chuẩn bị dữ liệu cho AI

**Chọn sản phẩm** ([ProductAdvisor](../backend/src/main/java/vn/haqua/shop/service/chat/ProductAdvisor.java)):

```
Lấy toàn bộ sản phẩm đang bán/hết hàng, bỏ danh mục đang ẩn
  ↓
Lọc đúng LOẠI (điều kiện cứng, không bao giờ gợi ý loại khác)
  ↓
Lọc tiếp: giá → tính năng → dòng máy → hãng → nhu cầu đồ họa/game
  ↓
Không còn gì? → bỏ bớt ít điều kiện nhất (ưu tiên bỏ giá trước, nhu cầu sau cùng)
                và dặn AI phải NÓI RÕ với khách điều kiện nào bị bỏ
  ↓
Sắp xếp: còn hàng lên trước, rồi theo:
   • "rẻ nhất"/"mạnh nhất" nếu khách nói
   • đồ họa/game có ngân sách: card mạnh nhất trong tầm; chưa có ngân sách: rẻ trước
   • văn phòng: máy không card rời, rẻ trước
   • còn lại: bán chạy trước
  ↓
6 sản phẩm đầu đưa cho AI  ·  3 sản phẩm đầu hiện thành thẻ cho khách
```

Nếu khách chỉ nói chung chung ("tư vấn", "gợi ý", "nên mua", "bán chạy") thì lấy hàng bán chạy. Nếu câu mới nhất không hỏi về sản phẩm thì **không hiện thẻ**.

**Dữ liệu gửi cho AI** ([ChatbotService](../backend/src/main/java/vn/haqua/shop/service/ChatbotService.java), [KnowledgeRetriever](../backend/src/main/java/vn/haqua/shop/service/KnowledgeRetriever.java)):

```
1. LỜI DẶN: tên trợ lý, giọng điệu, chỉ dựa vào dữ liệu được đưa, không bịa giá,
   giới thiệu đúng 3 sản phẩm đầu, không dùng bảng, + hướng dẫn thêm của quản trị
2. NGỮ CẢNH:
   • shop đang bán bao nhiêu máy tính / điện thoại / tai nghe
   • điều kiện của khách
   • danh sách sản phẩm: tên, giá, còn/hết hàng, tối đa 7 thông số quan trọng
   • TOÀN BỘ chính sách và câu hỏi thường gặp đang bật
3. LỊCH SỬ: 10 tin gần nhất (tin của nhân viên được tính như của trợ lý)
4. Ghi chú ẩn gắn vào câu cuối: đúng tên các sản phẩm đang hiện thẻ (ReplyGuide)
```

Gửi tới địa chỉ `/chat/completions` theo chuẩn OpenAI ([OpenAiCompatibleLlmClient](../backend/src/main/java/vn/haqua/shop/client/OpenAiCompatibleLlmClient.java)). Mặc định là Groq, đổi nhà cung cấp bằng `LLM_BASE_URL`, `LLM_MODEL`, `LLM_API_KEY` trong `backend/.env`. Thời gian chờ mặc định 15 giây.

#### 5.9.7. Chuyển cho nhân viên

**Bốn trạng thái của một hội thoại:**

| Trạng thái | Ai trả lời | Chuyển sang trạng thái khác khi |
|---|---|---|
| AI | Chatbot | Khách đòi gặp người → Chờ nhân viên · Nhân viên "Tiếp quản" → Nhân viên xử lý |
| Chờ nhân viên | Chưa ai (AI im lặng) | Nhân viên "Tiếp quản" → Nhân viên xử lý |
| Nhân viên xử lý | Nhân viên (AI im lặng) | "Trả lại cho AI" → AI |
| Đã đóng | Không ai | Khách nhắn tiếp → AI |

Nhân viên "Đóng" được hội thoại để chuyển sang **Đã đóng**.

**Phía khách:**

```
Bấm "Gặp nhân viên" (hoặc nhắn câu đòi gặp người)
  ⚙️ POST /api/chat/{mã phiên}/staff  →  trạng thái "Chờ nhân viên"
  🖥️ Từ lúc này, khi khung chat đang mở, cứ 5 giây hỏi tin mới
     GET /api/chat/{mã phiên}/messages?after={tin cuối đã có}
```

**Phía nhân viên** (`/admin/chatbot`):

```
🖥️ admin-chatbot: tải 50 hội thoại mới nhất và số liệu, làm mới mỗi 5 giây
  Chọn hội thoại → "Tiếp quản"     (người khác đang giữ → báo xung đột)
                 → trả lời         (phải tiếp quản trước)
                 → "Trả lại cho AI" hoặc "Đóng"
```

Chat không dùng kết nối thời gian thực (WebSocket); cả hai phía đều **hỏi định kỳ** mỗi 5 giây.

> **Hạn chế:** nhân viên tiếp quản một hội thoại đang ở trạng thái AI (khách chưa đòi gặp người) thì khung chat của khách **chưa tự hỏi tin mới**. Khách chỉ thấy sau khi gửi thêm một tin hoặc tải lại trang.

#### 5.9.8. Mua hàng ngay từ khung chat

```
Khách bấm "Thêm vào giỏ" trên thẻ sản phẩm
  ⚙️ POST /api/chat/cart  →  CartService.addItemFromChatbot
        → thêm như bình thường, đánh dấu giỏ "đến từ chatbot"
  → đơn đặt sau đó được ghi kênh Chatbot AI
```

#### 5.9.9. Cấu hình (chỉ Quản trị viên)

| Mục | Tác dụng |
|---|---|
| Tên hiển thị | Tên trợ lý trong khung chat và lời dặn AI |
| Giọng điệu | Thân thiện, chuyên nghiệp, ngắn gọn |
| Quy tắc chuyển giao | Xem 5.9.3 |
| Hướng dẫn thêm | Tối đa 2.000 ký tự, nối vào lời dặn AI |
| Bật/tắt | Tắt thì AI chỉ báo tạm ngừng |
| Nguồn kiến thức | Chỉ **bật/tắt**: danh mục sản phẩm, chính sách, FAQ, tra cứu đơn |

Nội dung chính sách và FAQ **chưa sửa được trên giao diện**. Chúng được nạp từ [DataSeeder.java](../backend/src/main/java/vn/haqua/shop/bootstrap/DataSeeder.java), chỉ khi bật nạp dữ liệu mẫu và hệ thống chưa có người dùng nào. Cơ sở dữ liệu không được nạp thì chatbot **không có nguồn kiến thức nào**, kể cả danh mục sản phẩm.

**Số liệu trên trang quản trị:** số hội thoại hôm nay (tính cả khung chat mở mà chưa hỏi gì), tỉ lệ AI tự xử lý, số đơn từ chatbot, điểm hài lòng. Điểm hài lòng **luôn là 0** vì khung chat chưa có chỗ cho khách chấm.

#### 5.9.10. Muốn đổi hành vi chatbot thì sửa ở đâu

| Muốn đổi | Nơi sửa |
|---|---|
| Giọng điệu, tên, hướng dẫn thêm | Trang `/admin/chatbot`, không cần code |
| Lời dặn cố định cho AI | `ChatbotService.systemPrompt` |
| Từ khóa đòi gặp người | `ChatbotService.wantsHuman` |
| Từ khóa nhận loại sản phẩm, nhu cầu, giá | `ChatIntentParser` |
| Cách lọc và xếp sản phẩm, số lượng đưa cho AI | `ProductAdvisor` (`LIMIT = 6`) |
| Số thẻ sản phẩm hiện ra | `KnowledgeRetriever` (`CARDS = 3`) |
| Thông số đưa cho AI | `ProductContext` (`KEY_SPECS`, `MAX_SPECS`) |
| Câu hỏi gợi ý sẵn | [chat-widget.ts](../frontend/src/app/features/chat/chat-widget.ts) (`quick`) |

Sửa các quy tắc chọn sản phẩm xong nên nhờ lập trình viên chạy lại bài kiểm tra trong `backend/src/test/java/vn/haqua/shop/service/chat/`.

### 5.10. Tài khoản của khách

```
/tai-khoan (cần đăng nhập)  →  /api/account/...  →  AccountService
   ├─ xem hồ sơ, điểm HaQua Xanh, địa chỉ
   ├─ sửa tên, email          (email đã thuộc người khác → báo lỗi)
   ├─ đổi mật khẩu            (phải đúng mật khẩu cũ)
   └─ thêm, sửa, xóa địa chỉ  (chỉ một địa chỉ mặc định)
```

Địa chỉ mặc định được điền sẵn ở trang đặt hàng.

### 5.11. Quản trị sản phẩm

```
Quản trị viên điền biểu mẫu
  🖥️ product-editor
        ├─ ảnh được nén rồi tải lên  →  /api/admin/uploads  (WebP/JPEG/PNG, tối đa 8 MB)
        ├─ đang gõ thì được chấm điểm SEO  →  /api/admin/seo/evaluate
        └─ bấm lưu
  ⚙️ AdminProductController  →  AdminProductService.create / update
        ├─ đường dẫn bị trùng? → báo lỗi
        ├─ nếu "Đăng bán": cần ít nhất 1 ảnh, giá bán không cao hơn giá gốc
        ├─ thương hiệu mới → tự tạo
        ├─ SKU mới bị trùng → báo lỗi
        ├─ chấm lại điểm SEO phía máy chủ
        └─ 🗄️ lưu; đổi đường dẫn thì ghi nhớ đường dẫn cũ
```

- **Lưu nháp** không đòi hỏi ảnh.
- Sản phẩm không bị xóa hẳn mà được **Ẩn**, có thể hiện lại.

File chính: [AdminProductService.java](../backend/src/main/java/vn/haqua/shop/service/AdminProductService.java), [product-editor.ts](../frontend/src/app/features/admin/product-editor.ts).

### 5.12. Các mục quản trị khác

Cùng một đường: `màn hình admin-… → admin-api.service → /api/admin/… → Controller → Service`.

| Mục | Quy tắc đáng nhớ |
|---|---|
| Tổng quan | Xem 7, 14, 30 ngày hoặc khoảng tự chọn (tối đa 366 ngày), xuất CSV. **Doanh thu tính mọi đơn chưa hủy, kể cả chưa thanh toán** |
| Danh mục | Ẩn được; còn sản phẩm thì không xóa được |
| Thương hiệu | Đổi tên sẽ đổi trên mọi sản phẩm; đang được dùng thì không xóa được |
| Banner | Sắp thứ tự, bật/tắt; liên kết phải bắt đầu bằng `/` hoặc `http(s)://` |
| Khuyến mãi | Phần trăm tối đa 100; "tạm dừng" là cho hết hạn ngay |
| Khách hàng | Chỉ khóa/mở khóa được tài khoản khách |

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
