# HaQua – Tài liệu nghiệp vụ

Nov 23, 2026 · @Phạm Nhật Minh

## 1. Tổng quan

HaQua là website bán laptop, điện thoại và tai nghe chính hãng, tối ưu SEO, có trợ lý AI tư vấn và trang quản trị. Tài liệu này được suy ra từ 13 màn hình trong bản thiết kế HaQua (5 trang cửa hàng, 4 trang quản trị, 4 thành phần dùng chung).

**Công nghệ:** Frontend Angular (SSR bằng Angular Universal để bot Google đọc được nội dung), Backend Java Spring Boot (REST API, Spring Security + JWT, Spring Data JPA), CSDL MySQL/PostgreSQL, dịch vụ LLM bên ngoài cho chatbot.

### Tác nhân (actor)

| Actor | Loại | Vai trò |
| --- | --- | --- |
| Khách vãng lai | Người | Xem, tìm, lọc sản phẩm, dùng giỏ hàng, đặt hàng không cần tài khoản, chat với AI, tra cứu đơn |
| Khách hàng thành viên | Người | Mọi quyền của khách vãng lai + đăng nhập, xem lịch sử đơn, viết đánh giá, tích điểm HaQua Xanh |
| Nhân viên CSKH | Người | Xem và xử lý đơn, tiếp quản hội thoại chatbot khi AI chuyển giao |
| Quản trị viên | Người | Toàn quyền: sản phẩm, SEO, đơn hàng, cấu hình chatbot, thống kê |
| Dịch vụ AI (LLM) | Hệ thống ngoài | Sinh câu trả lời cho chatbot từ nguồn kiến thức HaQua |
| Cổng thanh toán | Hệ thống ngoài | Xử lý QR chuyển khoản, ví điện tử, thẻ Visa/Mastercard, trả góp |

### Phạm vi

- **Có màn hình chi tiết:** Trang chủ, Danh sách sản phẩm, Chi tiết sản phẩm, Giỏ hàng, Thanh toán, Widget chat AI; Admin Tổng quan, Sản phẩm & SEO, Đơn hàng, Chatbot AI.
- **Chỉ có trên menu admin, chưa thiết kế:** Khách hàng, Khuyến mãi, SEO tổng, Nội dung (Cẩm nang), Cài đặt. Tài liệu mô tả ngắn các chức năng này.

### Điểm thiết kế còn thiếu cần chốt

- **Không có màn đăng nhập/đăng ký**, nhưng thiết kế lại có tích điểm HaQua Xanh, nút "Viết đánh giá" và trang admin. Tài liệu bổ sung UC Đăng ký/Đăng nhập; cần thêm màn hình tương ứng.
- **Màn Tra cứu đơn hàng** chỉ có link trên header, chưa có trang. Tài liệu giả định tra bằng mã đơn + số điện thoại (giống cách chatbot hỏi).
- **Thanh toán thẻ:** form thiết kế cho nhập số thẻ/CVV trực tiếp trên HaQua. Nên chuyển sang trang/iframe của cổng thanh toán để không phải lưu và xử lý dữ liệu thẻ (chuẩn PCI DSS).

## 2. Sơ đồ ERD

CSDL gồm 21 bảng, chia 5 nhóm: Người dùng, Sản phẩm & SEO, Giỏ hàng & Khuyến mãi, Đơn hàng & Thanh toán, Chatbot. Giá và tồn kho nằm ở **biến thể** (màu + dung lượng), không nằm ở sản phẩm, vì màn Chi tiết cho đổi giá theo dung lượng 128/256/512GB.

```mermaid
erDiagram
    USERS ||--o{ ADDRESSES : "có"
    USERS ||--o{ ORDERS : "đặt"
    USERS ||--o{ REVIEWS : "viết"
    USERS ||--o| CARTS : "sở hữu"
    USERS ||--o{ CHAT_CONVERSATIONS : "mở"
    CATEGORIES ||--o{ PRODUCTS : "chứa"
    CATEGORIES |o--o{ CATEGORIES : "cha-con"
    PRODUCTS ||--|{ PRODUCT_VARIANTS : "có"
    PRODUCTS ||--o{ PRODUCT_IMAGES : "có"
    PRODUCTS ||--o{ PRODUCT_SPECS : "có"
    PRODUCTS ||--|| SEO_META : "có"
    PRODUCTS ||--o{ REVIEWS : "nhận"
    CARTS ||--o{ CART_ITEMS : "gồm"
    PRODUCT_VARIANTS ||--o{ CART_ITEMS : "được thêm"
    PRODUCT_VARIANTS ||--o{ ORDER_ITEMS : "được bán"
    COUPONS |o--o{ ORDERS : "áp dụng"
    ORDERS ||--|{ ORDER_ITEMS : "gồm"
    ORDERS ||--o{ PAYMENTS : "thanh toán"
    ORDERS ||--o{ ORDER_STATUS_HISTORY : "lưu vết"
    ORDERS |o--o| CHAT_CONVERSATIONS : "sinh ra từ"
    CHAT_CONVERSATIONS ||--o{ CHAT_MESSAGES : "gồm"
    USERS |o--o{ CHAT_CONVERSATIONS : "nhân viên tiếp quản"
    USERS ||--o{ POSTS : "viết bài"

    USERS {
        bigint id PK
        varchar email UK
        varchar phone UK
        varchar password_hash
        varchar full_name
        enum role "CUSTOMER|STAFF|ADMIN"
        int green_points
        enum status "ACTIVE|LOCKED"
        datetime created_at
    }
    ADDRESSES {
        bigint id PK
        bigint user_id FK
        varchar receiver_name
        varchar phone
        varchar province
        varchar ward
        varchar detail
        boolean is_default
    }
    CATEGORIES {
        bigint id PK
        bigint parent_id FK
        varchar name
        varchar slug UK
        text seo_description
    }
    PRODUCTS {
        bigint id PK
        bigint category_id FK
        varchar name
        varchar slug UK
        varchar brand
        text description
        enum status "DRAFT|ACTIVE|OUT_OF_STOCK|HIDDEN"
        decimal rating_avg
        int review_count
        int sold_count
        datetime created_at
    }
    PRODUCT_VARIANTS {
        bigint id PK
        bigint product_id FK
        varchar sku UK
        varchar color
        varchar storage
        bigint price
        bigint original_price
        int stock
        int version "optimistic lock"
    }
    PRODUCT_IMAGES {
        bigint id PK
        bigint product_id FK
        varchar url
        varchar alt_text
        int sort_order
    }
    PRODUCT_SPECS {
        bigint id PK
        bigint product_id FK
        varchar spec_key
        varchar spec_value
    }
    SEO_META {
        bigint id PK
        bigint product_id FK
        varchar focus_keyword
        varchar meta_title "<=60"
        varchar meta_description "<=160"
        int seo_score
    }
    REVIEWS {
        bigint id PK
        bigint product_id FK
        bigint user_id FK
        bigint order_item_id FK
        tinyint stars
        text content
        enum status "PENDING|APPROVED|HIDDEN"
        datetime created_at
    }
    CARTS {
        bigint id PK
        bigint user_id FK "null nếu khách vãng lai"
        varchar session_token
        datetime updated_at
    }
    CART_ITEMS {
        bigint id PK
        bigint cart_id FK
        bigint variant_id FK
        int qty
        boolean selected
        boolean saved_for_later
    }
    COUPONS {
        bigint id PK
        varchar code UK
        enum type "PERCENT|FIXED"
        bigint value
        bigint max_discount
        bigint min_order
        datetime start_at
        datetime end_at
        int usage_limit
        int used_count
    }
    ORDERS {
        bigint id PK
        varchar code UK "HQ-yyMMdd-xxxx"
        bigint user_id FK "null nếu khách vãng lai"
        bigint coupon_id FK
        varchar receiver_name
        varchar phone
        varchar email
        varchar shipping_address
        enum channel "WEBSITE|CHATBOT|STORE"
        enum shipping_method "STANDARD|EXPRESS_2H|STORE_PICKUP"
        bigint subtotal
        bigint discount
        bigint shipping_fee
        bigint total
        enum payment_method "COD|QR|EWALLET|CARD|INSTALLMENT"
        enum payment_status "UNPAID|PAID|REFUNDED"
        enum status "PENDING|CONFIRMED|PACKING|SHIPPING|COMPLETED|CANCELLED"
        varchar invoice_tax_code
        varchar invoice_company
        varchar invoice_email
        int points_earned
        text note
        datetime created_at
    }
    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint variant_id FK
        varchar product_name "snapshot"
        varchar variant_label "snapshot"
        bigint unit_price "snapshot"
        int qty
    }
    ORDER_STATUS_HISTORY {
        bigint id PK
        bigint order_id FK
        varchar from_status
        varchar to_status
        bigint changed_by FK
        varchar note
        datetime changed_at
    }
    PAYMENTS {
        bigint id PK
        bigint order_id FK
        varchar method
        varchar provider_txn_id
        bigint amount
        int installment_months
        enum status "PENDING|SUCCESS|FAILED"
        datetime paid_at
    }
    CHAT_CONVERSATIONS {
        bigint id PK
        bigint user_id FK
        varchar session_token
        enum status "AI|WAITING_STAFF|STAFF|CLOSED"
        bigint assigned_staff_id FK
        bigint order_id FK
        varchar tag
        tinyint csat
        datetime started_at
    }
    CHAT_MESSAGES {
        bigint id PK
        bigint conversation_id FK
        enum sender "USER|BOT|STAFF"
        text content
        json product_refs
        datetime created_at
    }
    CHATBOT_CONFIG {
        bigint id PK
        varchar display_name
        enum tone "FRIENDLY|PROFESSIONAL|SHORT"
        enum handoff_rule "ASK_OR_UNSURE|ASK_ONLY|ORDER_OVER_30M"
        text extra_instructions
        boolean enabled
    }
    KNOWLEDGE_SOURCES {
        bigint id PK
        enum type "CATALOG|POLICY|FAQ|ORDER_LOOKUP"
        varchar name
        text content
        boolean enabled
    }
    POSTS {
        bigint id PK
        bigint author_id FK
        varchar title
        varchar slug UK
        varchar tag
        text content
        datetime published_at
    }
```

**Quyết định thiết kế cần lưu ý:**

- `ORDER_ITEMS` lưu **bản chụp** tên, biến thể, giá tại lúc mua. Sau này sản phẩm đổi giá hay bị xóa thì đơn cũ vẫn đúng.
- Tiền lưu kiểu `bigint` (đơn vị đồng), không dùng `double` để tránh sai số làm tròn.
- `PRODUCT_VARIANTS.version` dùng optimistic lock (`@Version` trong JPA) để 2 khách cùng mua món cuối cùng không làm tồn kho âm.
- `ORDER_STATUS_HISTORY` cho ra dòng thời gian trạng thái trong màn chi tiết đơn của admin.
- `FAQ` gộp vào `KNOWLEDGE_SOURCES` (type = FAQ) vì chatbot và trang chủ dùng chung một nguồn.

## 3. Sơ đồ class

Backend Spring Boot chia 3 tầng: `Controller` (nhận REST từ Angular) → `Service` (nghiệp vụ, `@Transactional`) → `Repository` (Spring Data JPA). Sơ đồ 3.1 là các lớp miền (entity) kèm hành vi nghiệp vụ; sơ đồ 3.2 là tầng service/controller.

### 3.1 Lớp miền (domain)

```mermaid
classDiagram
    class User {
        -Long id
        -String email
        -String phone
        -String passwordHash
        -String fullName
        -Role role
        -int greenPoints
        +addPoints(int points)
        +redeemPoints(int points)
    }
    class Address {
        -Long id
        -String receiverName
        -String phone
        -String province
        -String ward
        -String detail
        -boolean isDefault
    }
    class Category {
        -Long id
        -String name
        -String slug
        -Category parent
    }
    class Product {
        -Long id
        -String name
        -String slug
        -String brand
        -String description
        -ProductStatus status
        -BigDecimal ratingAvg
        -int reviewCount
        +minPrice() long
        +isPurchasable() boolean
        +recalcRating(int newStars)
    }
    class ProductVariant {
        -Long id
        -String sku
        -String color
        -String storage
        -long price
        -long originalPrice
        -int stock
        +discountPercent() int
        +decreaseStock(int qty)
        +increaseStock(int qty)
    }
    class ProductImage {
        -String url
        -String altText
        -int sortOrder
    }
    class SeoMeta {
        -String focusKeyword
        -String metaTitle
        -String metaDescription
        -int seoScore
        +calculateScore() int
    }
    class Review {
        -int stars
        -String content
        -ReviewStatus status
    }
    class Cart {
        -Long id
        -String sessionToken
        +addItem(ProductVariant v, int qty)
        +updateQty(Long itemId, int qty)
        +removeItem(Long itemId)
        +selectedSubtotal() long
    }
    class CartItem {
        -int qty
        -boolean selected
        -boolean savedForLater
        +lineTotal() long
    }
    class Coupon {
        -String code
        -CouponType type
        -long value
        -long minOrder
        -LocalDateTime endAt
        +isValid(long subtotal) boolean
        +discountFor(long subtotal) long
    }
    class Order {
        -Long id
        -String code
        -OrderChannel channel
        -ShippingMethod shippingMethod
        -PaymentMethod paymentMethod
        -PaymentStatus paymentStatus
        -OrderStatus status
        -long subtotal
        -long discount
        -long shippingFee
        -long total
        +advance(User by)
        +cancel(User by, String reason)
        +canCancel() boolean
    }
    class OrderItem {
        -String productName
        -String variantLabel
        -long unitPrice
        -int qty
    }
    class Payment {
        -String providerTxnId
        -long amount
        -int installmentMonths
        -PaymentResult status
    }
    class ChatConversation {
        -Long id
        -ConversationStatus status
        -String tag
        +handOffToStaff()
        +takeOver(User staff)
        +close(int csat)
    }
    class ChatMessage {
        -SenderType sender
        -String content
        -List~Long~ productRefs
    }
    class ChatbotConfig {
        -String displayName
        -Tone tone
        -HandoffRule handoffRule
        -String extraInstructions
        +buildSystemPrompt() String
    }
    class OrderStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
        PACKING
        SHIPPING
        COMPLETED
        CANCELLED
        +next() OrderStatus
    }

    User "1" --> "*" Address
    User "1" --> "0..1" Cart
    User "1" --> "*" Order
    Category "1" --> "*" Product
    Product "1" *-- "1..*" ProductVariant
    Product "1" *-- "*" ProductImage
    Product "1" *-- "1" SeoMeta
    Product "1" --> "*" Review
    Cart "1" *-- "*" CartItem
    CartItem "*" --> "1" ProductVariant
    Order "1" *-- "1..*" OrderItem
    Order "1" --> "*" Payment
    Order "*" --> "0..1" Coupon
    Order --> OrderStatus
    ChatConversation "1" *-- "*" ChatMessage
    ChatConversation "*" --> "0..1" User : staff
```

### 3.2 Tầng service và controller

```mermaid
classDiagram
    class AuthController {
        +register(RegisterRequest)
        +login(LoginRequest) JwtResponse
        +refresh(String refreshToken)
    }
    class ProductController {
        +search(ProductFilter, Pageable) Page~ProductCardDTO~
        +getBySlug(String slug) ProductDetailDTO
        +getReviews(Long id, Pageable)
        +postReview(Long id, ReviewRequest)
    }
    class CartController {
        +getCart() CartDTO
        +addItem(AddItemRequest)
        +updateItem(Long id, UpdateItemRequest)
        +removeItem(Long id)
        +applyCoupon(String code) CartSummaryDTO
    }
    class CheckoutController {
        +placeOrder(CheckoutRequest) OrderResultDTO
        +lookupOrder(String code, String phone) OrderTrackingDTO
        +paymentCallback(PaymentCallback)
    }
    class ChatController {
        +sendMessage(ChatRequest) ChatResponse
        +requestStaff(Long conversationId)
    }
    class AdminProductController {
        +list(ProductAdminFilter, Pageable)
        +create(ProductForm)
        +update(Long id, ProductForm)
        +importExcel(MultipartFile)
        +uploadImage(MultipartFile)
    }
    class AdminOrderController {
        +list(OrderFilter, Pageable)
        +detail(Long id)
        +advance(Long id)
        +cancel(Long id, String reason)
        +exportExcel(OrderFilter)
        +issueEInvoice(Long id)
    }
    class AdminChatbotController {
        +conversations(Pageable)
        +takeOver(Long id)
        +staffReply(Long id, String text)
        +getConfig()
        +saveConfig(ChatbotConfigForm)
    }
    class DashboardController {
        +summary(int rangeDays) DashboardDTO
        +exportReport(int rangeDays)
    }

    class ProductService
    class SeoService {
        +score(SeoMeta, Product) SeoReport
        +slugify(String name) String
    }
    class CartService
    class CouponService {
        +validate(String code, long subtotal) Coupon
    }
    class OrderService {
        +placeOrder(CheckoutRequest) Order
        +changeStatus(Long id, OrderStatus to, User by)
    }
    class ShippingFeeCalculator {
        +fee(ShippingMethod, String province, long subtotal) long
    }
    class PaymentService {
        +createPayment(Order) PaymentInstruction
        +handleCallback(PaymentCallback)
    }
    class InventoryService {
        +reserve(List~OrderItem~)
        +release(Order)
    }
    class ChatbotService {
        +reply(Long conversationId, String text) ChatResponse
    }
    class KnowledgeRetriever {
        +retrieve(String question) List~String~
    }
    class LlmClient {
        <<interface>>
        +complete(String systemPrompt, List~Message~ history) String
    }
    class PaymentGatewayClient {
        <<interface>>
        +createQr(Order) String
        +createCardSession(Order) String
    }
    class NotificationService {
        +sendOrderConfirmation(Order)
    }

    ProductController --> ProductService
    AdminProductController --> ProductService
    AdminProductController --> SeoService
    CartController --> CartService
    CartController --> CouponService
    CheckoutController --> OrderService
    CheckoutController --> PaymentService
    AdminOrderController --> OrderService
    ChatController --> ChatbotService
    AdminChatbotController --> ChatbotService
    OrderService --> InventoryService
    OrderService --> CouponService
    OrderService --> ShippingFeeCalculator
    OrderService --> PaymentService
    OrderService --> NotificationService
    PaymentService --> PaymentGatewayClient
    ChatbotService --> KnowledgeRetriever
    ChatbotService --> LlmClient
    ChatbotService --> CartService
    KnowledgeRetriever --> ProductService
```

`LlmClient` và `PaymentGatewayClient` là interface: đổi nhà cung cấp AI hay cổng thanh toán chỉ cần viết class cài đặt mới, không sửa service. Repository (`ProductRepository`, `OrderRepository`…) là interface `JpaRepository` mặc định nên không vẽ ra.

## 4. Biểu đồ chức năng tổng quát

Hệ thống chia 6 nhóm chức năng; mỗi chức năng con gắn mã use case để tra sang mục 7 và 8.

*Diagram: HaQua gồm 6 nhóm chức năng với 23 chức năng con (BFD HaQua · 6 nhóm, 23 chức năng)*

Nhóm Bán hàng và Sản phẩm & SEO chiếm 13/23 chức năng và là phần nên làm trước; nhóm Nội dung chưa có màn hình.

## 5. Biểu đồ phân cấp chức năng theo actor

Bốn actor người chia thành 2 cặp kế thừa, nên phân quyền chỉ cần 3 role: `CUSTOMER`, `STAFF`, `ADMIN` (khách vãng lai = chưa đăng nhập).

*Diagram: Thành viên kế thừa khách vãng lai, quản trị viên kế thừa nhân viên (Phân cấp chức năng theo 4 actor người)*

Phía Spring Security: `/api/admin/**` yêu cầu `STAFF` trở lên, các API của UC12–UC14, UC17–UC21 thêm `@PreAuthorize("hasRole('ADMIN')")`.

## 6. Use case và biểu đồ use case tổng quát

Hệ thống có 22 use case: 15 có màn hình hoặc nút bấm trong thiết kế, 7 chỉ có trên menu hoặc do tài liệu bổ sung.

| Mã | Use case | Actor chính | Màn hình thiết kế |
| --- | --- | --- | --- |
| UC01 | Đăng ký tài khoản | Khách vãng lai | Chưa có (bổ sung) |
| UC02 | Đăng nhập, đăng xuất | Thành viên, Nhân viên, QTV | Chưa có (bổ sung) |
| UC03 | Tìm kiếm sản phẩm | Khách | Header |
| UC04 | Xem trang chủ, lọc danh sách | Khách | Trang chủ, Tất cả sản phẩm |
| UC05 | Xem chi tiết sản phẩm | Khách | Chi tiết sản phẩm |
| UC06 | Quản lý giỏ hàng | Khách | Giỏ hàng |
| UC07 | Áp dụng mã giảm giá | Khách | Giỏ hàng |
| UC08 | Đặt hàng và thanh toán | Khách, Cổng thanh toán | Thanh toán |
| UC09 | Tra cứu đơn hàng | Khách | Chỉ có link trên header |
| UC10 | Đánh giá sản phẩm | Thành viên | Nút trên Chi tiết sản phẩm |
| UC11 | Chat với trợ lý AI | Khách, Dịch vụ AI | Widget chat |
| UC12 | Bảng điều khiển thống kê | QTV | Admin · Tổng quan |
| UC13 | Quản lý sản phẩm | QTV | Admin · Sản phẩm & SEO |
| UC14 | Tối ưu SEO sản phẩm | QTV | Admin · Sản phẩm & SEO |
| UC15 | Quản lý đơn hàng | Nhân viên, QTV | Admin · Đơn hàng |
| UC16 | Giám sát, tiếp quản hội thoại | Nhân viên, QTV | Admin · Chatbot AI |
| UC17 | Cấu hình chatbot AI | QTV | Admin · Chatbot AI |
| UC18 | Quản lý danh mục | QTV | Chưa có |
| UC19 | Quản lý mã giảm giá | QTV | Chỉ có trên menu |
| UC20 | Quản lý khách hàng | QTV | Chỉ có trên menu |
| UC21 | Quản lý bài viết Cẩm nang | QTV | Chỉ có trên menu |
| UC22 | Quản lý tài khoản cá nhân | Thành viên | Chưa có (bổ sung) |

Biểu đồ use case tổng quát tách làm hai cho dễ đọc. Mũi tên rỗng là quan hệ tổng quát hóa giữa actor: thành viên dùng được mọi use case của khách vãng lai.

*Diagram: Khách vãng lai dùng 9 use case; thành viên thêm 3 (Use case phía cửa hàng · 12 use case)*

Nhân viên CSKH cũng dùng UC02 để đăng nhập. Quản lý sản phẩm luôn bao gồm bước tối ưu SEO («include»), vì SEO nằm trong cùng panel chỉnh sửa.

*Diagram: Nhân viên xử lý đơn và chat; quản trị viên thêm 8 use case (Use case phía quản trị · 11 use case)*

## 7. Đặc tả use case

Mỗi use case được đặc tả bằng một bảng 9 dòng: Tên use case, Tác nhân chính, Mô tả, Điều kiện kích hoạt, Điều kiện trước, Điều kiện sau, Luồng chính, Luồng thay thế, Luồng ngoại lệ. Luồng thay thế là cách khác vẫn đạt mục tiêu; luồng ngoại lệ là lỗi khiến bước đó không thành công. Số hiệu như "4a" nghĩa là rẽ nhánh tại bước 4 của luồng chính. Chỗ thiết kế chưa nêu số liệu ghi *\[cần chốt\]*.

### UC01 – Đăng ký tài khoản

| **Tên Use case** | Đăng ký tài khoản |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai |
| **Mô tả** | Use case này cho phép khách vãng lai tạo tài khoản thành viên để tích điểm HaQua Xanh, xem lịch sử đơn và viết đánh giá. |
| **Điều kiện kích hoạt** | Khách nhấn "Đăng ký" trên header hoặc trên form đăng nhập. |
| **Điều kiện trước** | Khách chưa đăng nhập. |
| **Điều kiện sau** | - Tài khoản mới được lưu với vai trò CUSTOMER, trạng thái ACTIVE. - Giỏ hàng vãng lai được gộp vào tài khoản, khách ở trạng thái đã đăng nhập. |
| **Luồng chính** | 1. Khách nhấn "Đăng ký". 2. Hệ thống hiển thị form: họ tên, số điện thoại, email, mật khẩu. 3. Khách nhập thông tin và nhấn "Tạo tài khoản". 4. Hệ thống kiểm tra định dạng: SĐT 10 số bắt đầu bằng 0, mật khẩu ≥ 8 ký tự có chữ và số \[cần chốt\]. 5. Hệ thống kiểm tra email và SĐT chưa được dùng, mã hóa mật khẩu (BCrypt) và lưu tài khoản. 6. Hệ thống gộp giỏ hàng vãng lai vào tài khoản, đăng nhập khách và thông báo "Đăng ký thành công". |
| **Luồng thay thế** | Không có |
| **Luồng ngoại lệ** | 4a. Thông tin sai định dạng: hệ thống báo lỗi tại ô tương ứng, quay lại bước 3. 5a. Email hoặc SĐT đã tồn tại: hệ thống báo lỗi và gợi ý đăng nhập, use case kết thúc. |

### UC02 – Đăng nhập, đăng xuất

| **Tên Use case** | Đăng nhập, đăng xuất |
| --- | --- |
| **Tác nhân chính** | Khách hàng thành viên, Nhân viên CSKH, Quản trị viên |
| **Mô tả** | Use case này cho phép người dùng đã có tài khoản xác thực để dùng các chức năng theo quyền, và đăng xuất khi xong. |
| **Điều kiện kích hoạt** | Người dùng nhấn "Đăng nhập" hoặc truy cập một trang yêu cầu đăng nhập (ví dụ /admin, Viết đánh giá). |
| **Điều kiện trước** | - Người dùng đã có tài khoản ở trạng thái ACTIVE. - Người dùng chưa đăng nhập. |
| **Điều kiện sau** | - Người dùng nhận access token (15 phút) và refresh token (7 ngày). - Người dùng được chuyển đến trang đúng với vai trò. |
| **Luồng chính** | 1. Người dùng nhập email hoặc SĐT và mật khẩu, nhấn "Đăng nhập". 2. Hệ thống kiểm tra tài khoản và so khớp mật khẩu. 3. Hệ thống cấp token chứa mã người dùng và vai trò. 4. Hệ thống chuyển khách hàng về trang trước đó; nhân viên và quản trị viên vào trang /admin. |
| **Luồng thay thế** | 4a. Đăng xuất: người dùng nhấn "Đăng xuất", hệ thống thu hồi refresh token, xóa token ở trình duyệt và về trang chủ. |
| **Luồng ngoại lệ** | 2a. Sai tài khoản hoặc mật khẩu: hệ thống báo "Sai tài khoản hoặc mật khẩu" (không nói rõ sai phần nào), quay lại bước 1. 2b. Sai 5 lần liên tiếp: hệ thống khóa đăng nhập 15 phút \[cần chốt\], use case kết thúc. 2c. Tài khoản bị khóa bởi quản trị viên: hệ thống báo tài khoản bị khóa, use case kết thúc. |

### UC03 – Tìm kiếm sản phẩm

| **Tên Use case** | Tìm kiếm sản phẩm |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên |
| **Mô tả** | Use case này cho phép khách tìm sản phẩm theo từ khóa từ ô tìm kiếm trên header. |
| **Điều kiện kích hoạt** | Khách gõ từ khóa vào ô "Tìm kiếm" trên header. |
| **Điều kiện trước** | Không có. |
| **Điều kiện sau** | Hệ thống hiển thị gợi ý hoặc trang kết quả tìm kiếm. |
| **Luồng chính** | 1. Khách gõ từ khóa. 2. Sau 300 ms khách ngừng gõ, hệ thống hiển thị tối đa 6 gợi ý sản phẩm. 3. Khách nhấn Enter. 4. Hệ thống tìm không phân biệt dấu theo tên, thương hiệu, SKU; chỉ lấy sản phẩm đang bán hoặc hết hàng. 5. Hệ thống hiển thị trang kết quả /san-pham?q= với bộ lọc và sắp xếp như UC04. |
| **Luồng thay thế** | 3a. Khách chọn một gợi ý: hệ thống mở trang chi tiết sản phẩm (UC05). |
| **Luồng ngoại lệ** | 4a. Không có kết quả: hệ thống hiển thị "Không có sản phẩm phù hợp" kèm nút "Hỏi trợ lý AI" (UC11). |

### UC04 – Xem trang chủ và lọc danh sách sản phẩm

| **Tên Use case** | Xem trang chủ và lọc danh sách sản phẩm |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên |
| **Mô tả** | Use case này cho phép khách duyệt sản phẩm theo danh mục, khoảng giá, đánh giá và sắp xếp kết quả. |
| **Điều kiện kích hoạt** | Khách mở trang chủ, nhấn "Tất cả sản phẩm" hoặc một danh mục trên menu. |
| **Điều kiện trước** | Không có. |
| **Điều kiện sau** | Danh sách hiển thị đúng bộ lọc; bộ lọc nằm trên URL để chia sẻ được. |
| **Luồng chính** | 1. Hệ thống hiển thị trang chủ: banner nổi bật, 3 danh mục (Máy tính, Điện thoại, Tai nghe), sản phẩm nổi bật, ưu đãi, Cẩm nang, câu hỏi thường gặp. 2. Khách nhấn "Tất cả sản phẩm" hoặc một danh mục. 3. Khách chọn bộ lọc: danh mục, khoảng giá, đánh giá từ 4,7 sao, đang giảm giá, còn hàng; và cách sắp xếp: phổ biến, giá tăng, giá giảm, đánh giá cao. 4. Hệ thống trả danh sách kèm tổng số kết quả, số lượng theo từng bộ lọc và phân trang. 5. Khách nhấn một sản phẩm để xem chi tiết (UC05). |
| **Luồng thay thế** | 3a. Khách nhấn "Xóa tất cả": hệ thống bỏ mọi bộ lọc, quay lại bước 4. 5a. Khách nhấn "Thêm vào giỏ" trên thẻ sản phẩm: hệ thống thêm biến thể mặc định vào giỏ (UC06) và hiện thông báo "Đã thêm". |
| **Luồng ngoại lệ** | 4a. Không có sản phẩm phù hợp: hệ thống hiển thị trạng thái rỗng, nút "Xóa bộ lọc" và "Hỏi trợ lý AI". |

### UC05 – Xem chi tiết sản phẩm

| **Tên Use case** | Xem chi tiết sản phẩm |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên |
| **Mô tả** | Use case này cho phép khách xem đầy đủ thông tin sản phẩm và chọn biến thể (màu, dung lượng) để mua. |
| **Điều kiện kích hoạt** | Khách nhấn vào một sản phẩm hoặc mở trực tiếp đường dẫn /{slug} (ví dụ từ Google). |
| **Điều kiện trước** | Sản phẩm tồn tại và không ở trạng thái Nháp hoặc Ẩn. |
| **Điều kiện sau** | Biến thể được chọn sẵn sàng để thêm vào giỏ. |
| **Luồng chính** | 1. Hệ thống hiển thị trang chi tiết (render phía server, có meta title, meta description, dữ liệu cấu trúc Product). 2. Trang hiển thị: 4 ảnh, giá, % giảm, số đánh giá, số đã bán, mã SP, giá trả góp 0% (giá / 12 tháng), ưu đãi đi kèm, chính sách bảo hành. 3. Khách chọn màu và dung lượng. 4. Hệ thống cập nhật giá, giá gốc, % giảm, mã SP và giá trả góp theo biến thể. 5. Khách chọn số lượng và nhấn "Thêm vào giỏ" (UC06). 6. Khách xem các tab Mô tả, Thông số kỹ thuật, Đánh giá và mục "Thường được mua cùng". |
| **Luồng thay thế** | 5a. Khách nhấn "Mua ngay": hệ thống thêm vào giỏ và chuyển thẳng sang trang Thanh toán (UC08). |
| **Luồng ngoại lệ** | 1a. Đường dẫn không tồn tại: hệ thống trả trang 404 (mã HTTP 404), use case kết thúc. 4a. Biến thể hết hàng: hệ thống khóa nút mua và hiện "Hết hàng", quay lại bước 3. 5b. Số lượng vượt tồn kho: hệ thống giới hạn số lượng bằng tồn kho. |

### UC06 – Quản lý giỏ hàng

| **Tên Use case** | Quản lý giỏ hàng |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên |
| **Mô tả** | Use case này cho phép khách thêm, sửa số lượng, xóa và chọn các sản phẩm sẽ thanh toán trong giỏ hàng. |
| **Điều kiện kích hoạt** | Khách nhấn "Thêm vào giỏ" (trang danh sách, trang chi tiết, khung chat) hoặc nhấn biểu tượng Giỏ hàng trên header. |
| **Điều kiện trước** | Khách vãng lai có giỏ gắn với cookie phiên; thành viên có giỏ gắn với tài khoản. |
| **Điều kiện sau** | Giỏ hàng được lưu ở server; số lượng trên biểu tượng giỏ ở header được cập nhật. |
| **Luồng chính** | 1. Khách nhấn "Thêm vào giỏ" một biến thể. 2. Hệ thống kiểm tra tồn kho; nếu biến thể đã có trong giỏ thì cộng dồn số lượng. 3. Khách mở trang Giỏ hàng; hệ thống hiển thị từng dòng: tên, biến thể, số lượng, thành tiền, giá gốc, ô chọn. 4. Khách tăng/giảm số lượng, bỏ chọn, nhấn "Lưu để mua sau" hoặc "Xóa". 5. Hệ thống tính lại tóm tắt đơn: tạm tính, giảm giá sản phẩm, mã giảm giá, phí vận chuyển (miễn phí khi tiền hàng ≥ 500.000₫, ngược lại 30.000₫), tổng thanh toán. 6. Khách nhấn "Tiến hành thanh toán"; hệ thống chuyển sang UC08 với các dòng đang được chọn. |
| **Luồng thay thế** | 4a. Khách nhấn "Xóa mục đã chọn": hệ thống xóa tất cả dòng đang được chọn. 4b. Khách giảm số lượng về 0: hệ thống hỏi xác nhận rồi xóa dòng. 6a. Khách nhấn "Tiếp tục mua sắm": hệ thống quay về trang danh sách sản phẩm. |
| **Luồng ngoại lệ** | 2a. Số lượng vượt tồn kho: hệ thống báo "Chỉ còn N sản phẩm" và không thêm. 3a. Giỏ trống: hệ thống hiển thị "Giỏ hàng đang trống" và nút "Tiếp tục mua sắm". 6b. Không có dòng nào được chọn: nút thanh toán bị khóa. |

### UC07 – Áp dụng mã giảm giá

| **Tên Use case** | Áp dụng mã giảm giá |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên |
| **Mô tả** | Use case này cho phép khách nhập mã giảm giá (ví dụ HAQUA10) để giảm tổng tiền đơn hàng. |
| **Điều kiện kích hoạt** | Khách nhập mã vào ô "Mã giảm giá" và nhấn "Áp dụng" trong trang Giỏ hàng. |
| **Điều kiện trước** | Giỏ có ít nhất 1 dòng được chọn. |
| **Điều kiện sau** | - Mã được gắn vào giỏ, tổng thanh toán giảm tương ứng. - Lượt dùng của mã chỉ bị trừ khi đơn đặt thành công (UC08). |
| **Luồng chính** | 1. Khách nhập mã và nhấn "Áp dụng". 2. Hệ thống kiểm tra mã tồn tại, còn hạn, còn lượt dùng, tạm tính ≥ giá trị đơn tối thiểu. 3. Hệ thống tính tiền giảm: mã phần trăm = làm tròn (tạm tính × % / 1.000) × 1.000, không vượt mức giảm tối đa. 4. Hệ thống hiển thị dòng "Mã giảm giá −X₫" và tổng mới. |
| **Luồng thay thế** | 4a. Khách thay đổi giỏ sau khi áp mã: hệ thống tính lại tiền giảm. |
| **Luồng ngoại lệ** | 2a. Mã không tồn tại, hết hạn hoặc hết lượt: hệ thống báo lý do cụ thể, không áp dụng. 2b. Chưa đủ giá trị đơn tối thiểu: hệ thống báo còn thiếu bao nhiêu. 4b. Sau khi đổi giỏ không còn đủ điều kiện: hệ thống gỡ mã và thông báo. |

### UC08 – Đặt hàng và thanh toán

| **Tên Use case** | Đặt hàng và thanh toán |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên; Cổng thanh toán (phụ) |
| **Mô tả** | Use case này cho phép khách tạo đơn hàng từ các sản phẩm đã chọn trong giỏ và thanh toán bằng COD, QR, ví điện tử, thẻ hoặc trả góp. |
| **Điều kiện kích hoạt** | Khách nhấn "Tiến hành thanh toán" trong Giỏ hàng hoặc "Mua ngay" ở trang chi tiết. |
| **Điều kiện trước** | Giỏ có ít nhất 1 dòng được chọn và còn hàng. |
| **Điều kiện sau** | - Đơn hàng được tạo ở trạng thái Chờ xác nhận, mã dạng HQ-yyMMdd-xxxx. - Tồn kho được trừ, các dòng đã mua bị xóa khỏi giỏ, lượt dùng mã giảm giá được trừ. - Khách nhận SMS và email xác nhận. |
| **Luồng chính** | 1. Hệ thống hiển thị trang Thanh toán; thành viên được điền sẵn địa chỉ mặc định. 2. Khách nhập người nhận (họ tên\*, SĐT\*, email) và địa chỉ (tỉnh/thành\*, phường/xã\*, địa chỉ cụ thể\*, ghi chú). 3. Khách chọn vận chuyển: Giao tiêu chuẩn (1–3 ngày), Giao nhanh 2 giờ (Hà Nội, TP.HCM, +30.000₫) hoặc Nhận tại cửa hàng. 4. Khách chọn thanh toán khi nhận hàng (COD). 5. Hệ thống cập nhật tóm tắt: tạm tính, mã giảm, phí vận chuyển, tổng = tạm tính − mã giảm + phí ship, số điểm HaQua Xanh sẽ tích. 6. Khách nhấn "Đặt hàng". 7. Hệ thống tính lại giá từ CSDL, kiểm tra lại mã giảm giá, trừ tồn kho, tạo đơn (trong một giao dịch). 8. Hệ thống hiển thị "Đặt hàng thành công!" kèm mã đơn và thời gian giao dự kiến, rồi gửi SMS + email xác nhận. |
| **Luồng thay thế** | 2a. Khách bật "Xuất hóa đơn điện tử cho công ty": nhập mã số thuế, tên công ty, email nhận hóa đơn, tiếp tục bước 3. 4a. Chuyển khoản QR: sau bước 7 hệ thống hiển thị mã QR và nội dung chuyển khoản (ví dụ HQ0482); khi cổng thanh toán báo đã nhận đủ tiền, đơn chuyển Đã thanh toán và Đã xác nhận, tiếp tục bước 8. 4b. Thẻ, ví điện tử, trả góp 0%: sau bước 7 hệ thống chuyển khách sang trang của cổng thanh toán (HaQua không lưu số thẻ/CVV); thanh toán xong quay về bước 8. |
| **Luồng ngoại lệ** | 2b. Thiếu trường bắt buộc hoặc SĐT sai định dạng: hệ thống báo lỗi tại ô, không gửi yêu cầu. 4c. Thanh toán online thất bại: đơn giữ trạng thái Chưa thanh toán, khách được thanh toán lại hoặc đổi sang COD. 4d. Đơn QR chưa nhận tiền sau 30 phút \[cần chốt\]: hệ thống tự hủy đơn và hoàn tồn kho. 7a. Một sản phẩm vừa hết hàng hoặc đổi giá: hệ thống hủy giao dịch, báo dòng thay đổi và đưa khách về Giỏ hàng. 7b. Mã giảm giá vừa hết lượt: hệ thống gỡ mã, hiển thị tổng mới và yêu cầu khách xác nhận lại. |

### UC09 – Tra cứu đơn hàng

| **Tên Use case** | Tra cứu đơn hàng |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên |
| **Mô tả** | Use case này cho phép khách xem trạng thái và tiến trình xử lý đơn hàng đã đặt. |
| **Điều kiện kích hoạt** | Khách nhấn "Tra cứu đơn hàng" trên header (hoặc hỏi trợ lý AI về đơn hàng). |
| **Điều kiện trước** | Khách có mã đơn và SĐT đặt hàng, hoặc đã đăng nhập. |
| **Điều kiện sau** | Không thay đổi dữ liệu (trừ khi khách hủy đơn ở luồng thay thế). |
| **Luồng chính** | 1. Khách nhập mã đơn và SĐT, nhấn "Tra cứu". 2. Hệ thống tìm đơn khớp cả mã đơn và SĐT (giới hạn 10 lần/phút/IP). 3. Hệ thống hiển thị trạng thái hiện tại, dòng thời gian, sản phẩm, tổng tiền, trạng thái thanh toán; SĐT và địa chỉ được che một phần. |
| **Luồng thay thế** | 1a. Thành viên đã đăng nhập: hệ thống hiển thị danh sách đơn của mình, khách chọn một đơn, tiếp tục bước 3. 3a. Đơn đang Chờ xác nhận và khách nhấn "Hủy đơn": hệ thống hủy đơn, hoàn tồn kho và lượt mã giảm giá. |
| **Luồng ngoại lệ** | 2a. Không tìm thấy đơn khớp: hệ thống báo "Không tìm thấy đơn hàng" (không tiết lộ mã có tồn tại hay không). 2b. Vượt giới hạn tra cứu: hệ thống yêu cầu thử lại sau 1 phút. |

### UC10 – Đánh giá sản phẩm

| **Tên Use case** | Đánh giá sản phẩm |
| --- | --- |
| **Tác nhân chính** | Khách hàng thành viên |
| **Mô tả** | Use case này cho phép thành viên đã mua sản phẩm chấm 1–5 sao và viết nhận xét. |
| **Điều kiện kích hoạt** | Thành viên nhấn "Viết đánh giá" trong tab Đánh giá của trang chi tiết sản phẩm. |
| **Điều kiện trước** | - Thành viên đã đăng nhập. - Thành viên có đơn Hoàn tất chứa sản phẩm này. |
| **Điều kiện sau** | - Đánh giá hiển thị với nhãn "Đã mua hàng". - Điểm trung bình, số đánh giá và phân bố sao của sản phẩm được cập nhật. |
| **Luồng chính** | 1. Thành viên nhấn "Viết đánh giá". 2. Hệ thống hiển thị form: số sao, nội dung. 3. Thành viên chọn số sao, nhập nội dung (10–1.000 ký tự \[cần chốt\]) và nhấn "Gửi". 4. Hệ thống kiểm tra điều kiện đã mua, lưu đánh giá và tính lại điểm trung bình. 5. Hệ thống hiển thị đánh giá mới trong danh sách. |
| **Luồng thay thế** | 4a. Thành viên đã đánh giá dòng đơn này trước đó: hệ thống mở đánh giá cũ để sửa thay vì tạo mới. |
| **Luồng ngoại lệ** | 1a. Chưa đăng nhập: hệ thống chuyển sang UC02, xong quay lại bước 1. 4b. Chưa mua sản phẩm: hệ thống báo "Chỉ khách đã mua mới đánh giá được", use case kết thúc. |

### UC11 – Chat với trợ lý AI

| **Tên Use case** | Chat với trợ lý AI |
| --- | --- |
| **Tác nhân chính** | Khách vãng lai, Khách hàng thành viên; Dịch vụ AI (phụ) |
| **Mô tả** | Use case này cho phép khách được tư vấn chọn sản phẩm, hỏi chính sách, tra đơn và thêm sản phẩm vào giỏ ngay trong khung chat. |
| **Điều kiện kích hoạt** | Khách nhấn nút chat nổi hoặc nút "Hỏi trợ lý AI" trên trang chủ, trang danh sách. |
| **Điều kiện trước** | Chatbot đang bật (UC17). |
| **Điều kiện sau** | - Hội thoại và tin nhắn được lưu. - Đơn đặt sau khi thêm giỏ từ chat được ghi kênh Chatbot AI. |
| **Luồng chính** | 1. Khách mở khung chat; hệ thống hiển thị lời chào và các câu hỏi nhanh. 2. Khách gửi câu hỏi. 3. Hệ thống lấy ngữ cảnh từ các nguồn kiến thức đang bật (sản phẩm với giá và tồn kho thật, chính sách, câu hỏi thường gặp) và gửi cho dịch vụ AI theo cấu hình giọng điệu. 4. Hệ thống hiển thị câu trả lời, kèm thẻ sản phẩm (tên, giá) nếu có gợi ý, và dòng "AI có thể nhầm lẫn, hãy kiểm tra lại thông tin quan trọng". 5. Khách hỏi tiếp hoặc đóng khung chat. |
| **Luồng thay thế** | 2a. Khách nhấn "Gặp nhân viên" hoặc khớp quy tắc chuyển giao (AI không chắc chắn, đơn trên 30 triệu… theo UC17): hệ thống chuyển hội thoại sang chờ nhân viên (UC16). 3a. Khách hỏi về đơn hàng: hệ thống hỏi mã đơn và SĐT, xác minh rồi trả trạng thái đơn (UC09). 4a. Khách nhấn thêm vào giỏ trên thẻ sản phẩm: hệ thống thực hiện UC06 và đánh dấu kênh Chatbot AI. |
| **Luồng ngoại lệ** | 3b. Dịch vụ AI lỗi hoặc không trả lời trong 15 giây: hệ thống trả câu xin lỗi chuẩn và nút "Gặp nhân viên". |

### UC12 – Xem bảng điều khiển thống kê

| **Tên Use case** | Xem bảng điều khiển thống kê |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên nắm doanh thu, đơn hàng, khách mới, hiệu quả chatbot và hàng sắp hết. |
| **Điều kiện kích hoạt** | Quản trị viên đăng nhập và mở mục "Tổng quan" trong trang quản trị. |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | Không thay đổi dữ liệu. |
| **Luồng chính** | 1. Quản trị viên mở "Tổng quan" và chọn khoảng 7, 14 hoặc 30 ngày. 2. Hệ thống hiển thị 4 chỉ số (Doanh thu, Đơn hàng, Khách hàng mới, Tỉ lệ chuyển đổi) kèm % so với kỳ trước. 3. Hệ thống hiển thị biểu đồ doanh thu theo ngày, doanh thu theo danh mục, số liệu chatbot hôm nay, đơn gần đây, sản phẩm bán chạy và cảnh báo sắp hết hàng (tồn ≤ 5 \[cần chốt\]). 4. Quản trị viên xem xong và rời trang. |
| **Luồng thay thế** | 3a. Quản trị viên nhấn vào một cột biểu đồ: hệ thống hiển thị doanh thu ngày đó. 4a. Quản trị viên nhấn "Xuất báo cáo": hệ thống tải file Excel theo khoảng đang chọn. |
| **Luồng ngoại lệ** | 2a. Chưa có dữ liệu trong khoảng đã chọn: hệ thống hiển thị giá trị 0 và biểu đồ trống. |

### UC13 – Quản lý sản phẩm

| **Tên Use case** | Quản lý sản phẩm |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên thêm, sửa, ẩn sản phẩm và quản lý giá, tồn kho, hình ảnh. |
| **Điều kiện kích hoạt** | Quản trị viên nhấn "Thêm sản phẩm" hoặc "Sửa" trong mục "Sản phẩm". |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | - Sản phẩm được lưu ở trạng thái Nháp hoặc Đang bán. - Trang sản phẩm, sitemap và dữ liệu của chatbot được cập nhật. |
| **Luồng chính** | 1. Quản trị viên mở "Sản phẩm"; hệ thống hiển thị danh sách theo tab Tất cả, Đang bán, Hết hàng, Nháp. 2. Quản trị viên nhấn "Thêm sản phẩm" (hoặc "Sửa" một dòng). 3. Hệ thống hiển thị panel chỉnh sửa. 4. Quản trị viên nhập tên, danh mục, tồn kho, giá bán, giá gốc, tải ảnh (WebP, ≤ 300 KB, có văn bản thay thế alt) và phần SEO (UC14). 5. Quản trị viên nhấn "Đăng bán". 6. Hệ thống kiểm tra: giá bán ≤ giá gốc, SKU không trùng, có ít nhất 1 ảnh; lưu sản phẩm ở trạng thái Đang bán. 7. Hệ thống thông báo lưu thành công và cập nhật danh sách. |
| **Luồng thay thế** | 2a. Quản trị viên nhấn "Nhập từ Excel": tải file theo mẫu, hệ thống đọc từng dòng, lưu dòng hợp lệ ở trạng thái Nháp và báo các dòng lỗi. 5a. Quản trị viên nhấn "Lưu nháp": hệ thống chỉ kiểm tra tên và danh mục, lưu ở trạng thái Nháp. 6a. Tồn kho bằng 0: hệ thống tự chuyển trạng thái Hết hàng; nhập thêm hàng thì trở lại Đang bán. 6b. Slug bị đổi: hệ thống tạo chuyển hướng 301 từ đường dẫn cũ. |
| **Luồng ngoại lệ** | 2b. Xóa sản phẩm đã có trong đơn hàng: hệ thống không cho xóa, chỉ cho chuyển trạng thái Ẩn. 6c. Dữ liệu không hợp lệ: hệ thống báo lỗi tại ô, không lưu, quay lại bước 4. |

### UC14 – Tối ưu SEO sản phẩm

| **Tên Use case** | Tối ưu SEO sản phẩm |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên đặt từ khóa, đường dẫn, meta title và meta description để sản phẩm hiển thị tốt trên Google. |
| **Điều kiện kích hoạt** | Quản trị viên điền phần "Tối ưu SEO" trong panel chỉnh sửa sản phẩm (UC13). |
| **Điều kiện trước** | Quản trị viên đang mở panel chỉnh sửa sản phẩm. |
| **Điều kiện sau** | Thông tin SEO được lưu cùng sản phẩm; trang chi tiết dùng meta mới. |
| **Luồng chính** | 1. Quản trị viên nhập từ khóa chính. 2. Hệ thống tự sinh slug từ tên sản phẩm (bỏ dấu, nối bằng dấu -). 3. Quản trị viên nhập meta title (bộ đếm /60) và meta description (bộ đếm /160). 4. Hệ thống cập nhật khung "Xem trước trên Google" và điểm SEO /100 kèm danh sách tiêu chí đạt/chưa đạt: từ khóa có trong title, description, slug; title 30–60 ký tự; description 120–160 ký tự; mọi ảnh có alt. 5. Quản trị viên lưu sản phẩm; hệ thống chấm lại điểm phía server và lưu. |
| **Luồng thay thế** | 2a. Quản trị viên sửa slug thủ công: hệ thống giữ slug đã sửa, không tự sinh nữa. |
| **Luồng ngoại lệ** | 5a. Slug trùng với sản phẩm khác: hệ thống báo lỗi, quay lại bước 2. |

### UC15 – Quản lý đơn hàng

| **Tên Use case** | Quản lý đơn hàng |
| --- | --- |
| **Tác nhân chính** | Nhân viên CSKH, Quản trị viên |
| **Mô tả** | Use case này cho phép nhân viên xử lý đơn từ Website, Chatbot AI và Cửa hàng cho đến khi hoàn tất. |
| **Điều kiện kích hoạt** | Nhân viên mở mục "Đơn hàng" trong trang quản trị và chọn một đơn. |
| **Điều kiện trước** | Nhân viên đã đăng nhập với quyền STAFF hoặc ADMIN. |
| **Điều kiện sau** | - Trạng thái đơn được cập nhật và ghi lịch sử (ai đổi, lúc nào). - Khách nhận thông báo trạng thái mới. |
| **Luồng chính** | 1. Nhân viên lọc đơn theo tab: Tất cả, Chờ xác nhận, Đang xử lý, Đang giao, Hoàn tất, Đã hủy. 2. Nhân viên chọn một đơn; hệ thống hiển thị chi tiết: kênh, dòng thời gian, khách, SĐT, địa chỉ, thanh toán, sản phẩm, tổng. 3. Nhân viên nhấn nút chuyển bước (Xác nhận đơn → Bắt đầu đóng gói → Giao cho vận chuyển → Xác nhận đã giao). 4. Hệ thống kiểm tra bước chuyển hợp lệ theo thứ tự Chờ xác nhận → Đã xác nhận → Đang đóng gói → Đang giao → Hoàn tất. 5. Hệ thống lưu trạng thái, ghi lịch sử và gửi thông báo cho khách. 6. Khi đơn Hoàn tất: đơn COD được đánh dấu Đã thanh toán, thành viên được cộng điểm HaQua Xanh. |
| **Luồng thay thế** | 1a. Nhân viên nhấn "Xuất Excel": hệ thống xuất danh sách theo bộ lọc hiện tại. 3a. Nhân viên nhấn "Hủy đơn" (chỉ khi đơn chưa Đang giao): nhập lý do, hệ thống chuyển Đã hủy, hoàn tồn kho, hoàn lượt mã giảm giá; nếu đã thanh toán online thì tạo yêu cầu hoàn tiền. 3b. Nhân viên nhấn "In phiếu giao": hệ thống tạo file PDF phiếu giao. 3c. Nhân viên nhấn "Xuất HĐ điện tử" (đơn có mã số thuế): hệ thống gửi thông tin sang nhà cung cấp hóa đơn điện tử. |
| **Luồng ngoại lệ** | 3d. Hủy đơn đang giao: hệ thống không cho phép (cần quy trình trả hàng, ngoài phạm vi thiết kế). 4a. Đơn đã bị người khác đổi trạng thái: hệ thống báo lỗi và tải lại đơn. |

### UC16 – Giám sát và tiếp quản hội thoại chatbot

| **Tên Use case** | Giám sát và tiếp quản hội thoại chatbot |
| --- | --- |
| **Tác nhân chính** | Nhân viên CSKH, Quản trị viên |
| **Mô tả** | Use case này cho phép nhân viên theo dõi các hội thoại của trợ lý AI và trả lời thay AI khi cần. |
| **Điều kiện kích hoạt** | Nhân viên mở mục "Chatbot AI", hoặc có hội thoại được gắn nhãn "Cần nhân viên". |
| **Điều kiện trước** | Nhân viên đã đăng nhập với quyền STAFF hoặc ADMIN. |
| **Điều kiện sau** | Hội thoại được gán cho nhân viên; tin nhắn của nhân viên được lưu và gửi tới khách theo thời gian thực. |
| **Luồng chính** | 1. Hệ thống hiển thị 4 chỉ số (Hội thoại hôm nay, AI tự xử lý, Đơn từ chatbot, Hài lòng CSAT) và danh sách hội thoại có nhãn (Đã chốt đơn, AI xử lý, Cần nhân viên). 2. Nhân viên chọn một hội thoại; hệ thống hiển thị toàn bộ tin nhắn và trang khách đang xem. 3. Nhân viên nhấn "Tiếp quản"; hệ thống ngừng để AI trả lời hội thoại này. 4. Nhân viên nhập và gửi tin; khách nhận ngay trong khung chat. 5. Nhân viên nhấn "Trả lại cho AI" hoặc đóng hội thoại. |
| **Luồng thay thế** | 2a. Nhân viên chỉ xem, không can thiệp: use case kết thúc sau bước 2. 5a. Đóng hội thoại: hệ thống mời khách chấm điểm hài lòng. |
| **Luồng ngoại lệ** | 3a. Nhân viên khác đã tiếp quản: hệ thống báo tên người đang xử lý và chỉ cho xem. |

### UC17 – Cấu hình chatbot AI

| **Tên Use case** | Cấu hình chatbot AI |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên đặt tên, giọng điệu, nguồn kiến thức và quy tắc chuyển nhân viên cho trợ lý AI. |
| **Điều kiện kích hoạt** | Quản trị viên mở phần "Cấu hình trợ lý" trong mục "Chatbot AI". |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | Cấu hình mới được áp dụng cho tin nhắn kế tiếp của mọi hội thoại. |
| **Luồng chính** | 1. Hệ thống hiển thị cấu hình hiện tại. 2. Quản trị viên sửa tên hiển thị và chọn giọng điệu: Thân thiện, Chuyên nghiệp hoặc Ngắn gọn. 3. Quản trị viên bật/tắt nguồn kiến thức: Danh mục sản phẩm, Chính sách đổi trả và bảo hành, Câu hỏi thường gặp, Tra cứu đơn hàng. 4. Quản trị viên chọn quy tắc chuyển nhân viên: khách yêu cầu hoặc AI không chắc chắn / chỉ khi khách yêu cầu / đơn trên 30 triệu, và nhập hướng dẫn thêm cho AI. 5. Quản trị viên nhấn "Lưu cấu hình"; hệ thống lưu và thông báo thành công. |
| **Luồng thay thế** | 2a. Quản trị viên tắt toàn bộ chatbot: khung chat chuyển sang form để lại SĐT cho nhân viên gọi lại. |
| **Luồng ngoại lệ** | 5a. Tên trống hoặc hướng dẫn quá 2.000 ký tự \[cần chốt\]: hệ thống báo lỗi, không lưu. |

### UC18 – Quản lý danh mục

| **Tên Use case** | Quản lý danh mục |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên thêm, sửa, sắp xếp danh mục và danh mục con. |
| **Điều kiện kích hoạt** | Quản trị viên mở mục quản lý danh mục (chưa có màn hình thiết kế). |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | Danh mục được lưu; menu cửa hàng và trang danh mục cập nhật. |
| **Luồng chính** | 1. Hệ thống hiển thị cây danh mục. 2. Quản trị viên nhấn "Thêm" hoặc "Sửa". 3. Quản trị viên nhập tên, danh mục cha, slug, mô tả SEO cuối trang danh mục. 4. Quản trị viên nhấn "Lưu"; hệ thống kiểm tra slug không trùng và lưu. |
| **Luồng thay thế** | 2a. Quản trị viên kéo thả để đổi thứ tự: hệ thống lưu thứ tự mới. |
| **Luồng ngoại lệ** | 2b. Xóa danh mục còn sản phẩm: hệ thống không cho xóa. 4a. Slug trùng: hệ thống báo lỗi, quay lại bước 3. |

### UC19 – Quản lý mã giảm giá

| **Tên Use case** | Quản lý mã giảm giá |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên tạo và theo dõi các mã giảm giá. |
| **Điều kiện kích hoạt** | Quản trị viên mở mục "Khuyến mãi" trên menu quản trị (chưa có màn hình thiết kế). |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | Mã giảm giá được lưu và dùng được ở UC07 trong thời hạn đã đặt. |
| **Luồng chính** | 1. Hệ thống hiển thị danh sách mã kèm số lượt đã dùng. 2. Quản trị viên nhấn "Tạo mã". 3. Quản trị viên nhập mã, loại (phần trăm hoặc số tiền), giá trị, đơn tối thiểu, giảm tối đa, thời gian bắt đầu/kết thúc, số lượt. 4. Quản trị viên nhấn "Lưu"; hệ thống kiểm tra mã không trùng và lưu. |
| **Luồng thay thế** | 2a. Quản trị viên tạm ngưng một mã: hệ thống đặt ngày kết thúc là hiện tại. |
| **Luồng ngoại lệ** | 4a. Mã trùng hoặc ngày kết thúc trước ngày bắt đầu: hệ thống báo lỗi, quay lại bước 3. |

### UC20 – Quản lý khách hàng

| **Tên Use case** | Quản lý khách hàng |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên xem thông tin, lịch sử mua và khóa/mở tài khoản khách hàng. |
| **Điều kiện kích hoạt** | Quản trị viên mở mục "Khách hàng" trên menu quản trị (chưa có màn hình thiết kế). |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | Trạng thái tài khoản khách được cập nhật (nếu có thao tác khóa/mở). |
| **Luồng chính** | 1. Hệ thống hiển thị danh sách khách: tên, SĐT, email, số đơn, tổng chi tiêu, điểm HaQua Xanh. 2. Quản trị viên tìm và chọn một khách. 3. Hệ thống hiển thị chi tiết và lịch sử đơn của khách. |
| **Luồng thay thế** | 3a. Quản trị viên nhấn "Khóa tài khoản" và xác nhận: hệ thống khóa, khách không đăng nhập được; "Mở khóa" làm ngược lại. |
| **Luồng ngoại lệ** | 2a. Không tìm thấy khách: hệ thống hiển thị danh sách rỗng. |

### UC21 – Quản lý bài viết Cẩm nang

| **Tên Use case** | Quản lý bài viết Cẩm nang |
| --- | --- |
| **Tác nhân chính** | Quản trị viên |
| **Mô tả** | Use case này cho phép quản trị viên soạn và xuất bản bài hướng dẫn hiển thị trong mục Cẩm nang công nghệ. |
| **Điều kiện kích hoạt** | Quản trị viên mở mục "Nội dung" trên menu quản trị (chưa có màn hình thiết kế). |
| **Điều kiện trước** | Quản trị viên đã đăng nhập với quyền ADMIN. |
| **Điều kiện sau** | Bài viết được lưu nháp hoặc xuất bản lên trang chủ và trang Cẩm nang. |
| **Luồng chính** | 1. Hệ thống hiển thị danh sách bài viết. 2. Quản trị viên nhấn "Viết bài". 3. Quản trị viên nhập tiêu đề, thẻ, nội dung, ảnh, meta title, meta description. 4. Quản trị viên nhấn "Xuất bản"; hệ thống kiểm tra slug không trùng, lưu và hiển thị bài. |
| **Luồng thay thế** | 4a. Quản trị viên nhấn "Lưu nháp": hệ thống lưu, chưa hiển thị cho khách. |
| **Luồng ngoại lệ** | 4b. Thiếu tiêu đề hoặc slug trùng: hệ thống báo lỗi, quay lại bước 3. |

### UC22 – Quản lý tài khoản cá nhân

| **Tên Use case** | Quản lý tài khoản cá nhân |
| --- | --- |
| **Tác nhân chính** | Khách hàng thành viên |
| **Mô tả** | Use case này cho phép thành viên sửa thông tin cá nhân, sổ địa chỉ, đổi mật khẩu và xem đơn đã mua, điểm HaQua Xanh. |
| **Điều kiện kích hoạt** | Thành viên nhấn vào tên tài khoản trên header và chọn "Tài khoản của tôi". |
| **Điều kiện trước** | Thành viên đã đăng nhập. |
| **Điều kiện sau** | Thông tin tài khoản được cập nhật. |
| **Luồng chính** | 1. Hệ thống hiển thị thông tin cá nhân, sổ địa chỉ, đơn đã mua và số điểm. 2. Thành viên sửa họ tên, email hoặc thêm/sửa địa chỉ, chọn địa chỉ mặc định. 3. Thành viên nhấn "Lưu"; hệ thống kiểm tra và lưu. |
| **Luồng thay thế** | 1a. Thành viên chọn một đơn đã mua: hệ thống hiển thị chi tiết như UC09. 2a. Thành viên chọn "Đổi mật khẩu": nhập mật khẩu cũ và mới, hệ thống kiểm tra mật khẩu cũ rồi lưu và đăng xuất các phiên khác. |
| **Luồng ngoại lệ** | 2b. Mật khẩu cũ sai: hệ thống báo lỗi, không đổi. 3a. Email mới đã thuộc tài khoản khác: hệ thống báo lỗi. |

## 8. Biểu đồ hoạt động và tuần tự

Mỗi chức năng có một biểu đồ hoạt động (luồng nghiệp vụ, có rẽ nhánh) và một biểu đồ tuần tự (Angular → Controller → Service → Repository/hệ thống ngoài). Biểu đồ viết bằng Mermaid: dán vào mermaid.live, draw.io hoặc plugin Mermaid của Obsidian/IntelliJ để xem và xuất ảnh. Trên biểu đồ tuần tự, `FE` = ứng dụng Angular, `DB` = các repository JPA.

### 8.1 UC01 – Đăng ký

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Nhập họ tên, SĐT, email, mật khẩu]
    B --> C{Định dạng hợp lệ?}
    C -- Không --> B
    C -- Có --> D{Email/SĐT đã tồn tại?}
    D -- Có --> E[Báo lỗi, gợi ý đăng nhập] --> Z([Kết thúc])
    D -- Không --> F[Mã hóa mật khẩu, lưu user]
    F --> G[Gộp giỏ vãng lai vào tài khoản]
    G --> H[Cấp JWT, đăng nhập] --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as AuthController
    participant S as AuthService
    participant CS as CartService
    participant DB
    K->>FE: Điền form đăng ký
    FE->>C: POST /api/auth/register
    C->>S: register(req)
    S->>DB: existsByEmailOrPhone()
    alt Đã tồn tại
        S-->>C: DuplicateException
        C-->>FE: 409 Conflict
    else Chưa có
        S->>DB: save(user, BCrypt(password))
        S->>CS: mergeGuestCart(sessionToken, userId)
        S-->>C: JwtResponse
        C-->>FE: 201 + token
        FE-->>K: Đã đăng nhập
    end
```

### 8.2 UC02 – Đăng nhập

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Nhập tài khoản, mật khẩu]
    B --> C{Tài khoản đang bị khóa tạm?}
    C -- Có --> D[Báo thử lại sau] --> Z([Kết thúc])
    C -- Không --> E{Mật khẩu đúng?}
    E -- Không --> F[Tăng đếm sai] --> G{Sai ≥ 5 lần?}
    G -- Có --> H[Khóa 15 phút] --> Z
    G -- Không --> B
    E -- Đúng --> I[Cấp access + refresh token]
    I --> J{Role?}
    J -- CUSTOMER --> K[Về trang trước] --> Z
    J -- STAFF/ADMIN --> L[Vào /admin] --> Z
```

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant FE
    participant C as AuthController
    participant AM as AuthenticationManager
    participant J as JwtProvider
    U->>FE: Nhập tài khoản, mật khẩu
    FE->>C: POST /api/auth/login
    C->>AM: authenticate(username, password)
    alt Sai thông tin
        AM-->>C: BadCredentialsException
        C-->>FE: 401
    else Đúng
        AM-->>C: Authentication(role)
        C->>J: generate(userId, role)
        J-->>C: access + refresh token
        C-->>FE: 200 JwtResponse
        FE->>FE: Lưu token, AuthGuard điều hướng theo role
    end
```

### 8.3 UC03 – Tìm kiếm sản phẩm

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Gõ từ khóa]
    B --> C[Chờ 300 ms, gọi gợi ý]
    C --> D{Khách chọn gợi ý?}
    D -- Có --> E[Mở chi tiết sản phẩm] --> Z([Kết thúc])
    D -- Nhấn Enter --> F[Tìm không dấu theo tên, hãng, SKU]
    F --> G{Có kết quả?}
    G -- Có --> H[Hiển trang kết quả] --> Z
    G -- Không --> I[Gợi ý hỏi trợ lý AI] --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as ProductController
    participant S as ProductService
    participant DB
    K->>FE: Gõ từ khóa
    FE->>C: GET /api/products/suggest?q= (debounce 300ms)
    C->>S: suggest(q)
    S->>DB: tìm theo cột name_unaccent LIKE, limit 6
    DB-->>S: danh sách
    S-->>FE: List~ProductSuggestDTO~
    K->>FE: Nhấn Enter
    FE->>C: GET /api/products?q=&page=0
    C->>S: search(filter, pageable)
    S->>DB: query + count
    S-->>FE: Page~ProductCardDTO~
    FE-->>K: Trang kết quả / trạng thái rỗng
```

### 8.4 UC04 – Lọc danh sách sản phẩm

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Mở Tất cả sản phẩm / danh mục]
    B --> C[Chọn bộ lọc và cách sắp xếp]
    C --> D[Đẩy bộ lọc lên URL, gọi API]
    D --> E{Có sản phẩm?}
    E -- Không --> F[Hiển trạng thái rỗng + nút Xóa bộ lọc]
    F --> C
    E -- Có --> G[Hiển lưới sản phẩm + phân trang]
    G --> H{Khách làm gì tiếp?}
    H -- Đổi lọc --> C
    H -- Xem sản phẩm --> I[UC05] --> Z([Kết thúc])
    H -- Thêm vào giỏ --> J[UC06] --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as ProductController
    participant S as ProductService
    participant DB
    K->>FE: Chọn danh mục, giá, sao, sắp xếp
    FE->>FE: router.navigate(queryParams)
    FE->>C: GET /api/products?category=&priceMin=&priceMax=&minRating=&onSale=&inStock=&sort=&page=
    C->>S: search(ProductFilter, Pageable)
    S->>DB: Specification query (chỉ ACTIVE/OUT_OF_STOCK)
    S->>DB: đếm theo từng bộ lọc (facet)
    DB-->>S: kết quả
    S-->>C: Page + facets
    C-->>FE: 200
    FE-->>K: Lưới sản phẩm, số lượng mỗi bộ lọc
```

### 8.5 UC05 – Xem chi tiết sản phẩm

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Mở URL /slug]
    B --> C{Sản phẩm tồn tại và đang hiển thị?}
    C -- Không --> D[Trang 404] --> Z([Kết thúc])
    C -- Có --> E[Render SSR: ảnh, giá, meta, JSON-LD]
    E --> F[Chọn màu, dung lượng]
    F --> G[Cập nhật giá, % giảm, mã SP, trả góp]
    G --> H{Biến thể còn hàng?}
    H -- Không --> I[Khóa nút mua] --> F
    H -- Có --> J[Chọn số lượng]
    J --> K{Thêm vào giỏ hay Mua ngay?}
    K -- Thêm --> L[UC06, hiện thông báo] --> Z
    K -- Mua ngay --> M[UC06 rồi chuyển UC08] --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant SSR as Angular SSR (Node)
    participant C as ProductController
    participant S as ProductService
    participant DB
    K->>SSR: GET /dien-thoai-nova-x-5g
    SSR->>C: GET /api/products/slug/{slug}
    C->>S: getDetail(slug)
    S->>DB: product + variants + images + specs + seo
    alt Không thấy
        S-->>C: NotFoundException
        C-->>SSR: 404
        SSR-->>K: HTML trang 404, status 404
    else Có
        S-->>C: ProductDetailDTO
        C-->>SSR: 200
        SSR-->>K: HTML đầy đủ + meta + JSON-LD
        K->>SSR: Chọn biến thể (xử lý ở client, không gọi API)
    end
```

### 8.6 UC06 – Quản lý giỏ hàng

```mermaid
flowchart TD
    A([Bắt đầu]) --> B{Thao tác}
    B -- Thêm --> C{Đủ tồn kho?}
    C -- Không --> D[Báo chỉ còn N] --> B
    C -- Có --> E{Đã có biến thể trong giỏ?}
    E -- Có --> F[Cộng dồn số lượng]
    E -- Không --> G[Tạo dòng mới]
    B -- Đổi số lượng --> H{Số lượng = 0?}
    H -- Có --> I[Hỏi xác nhận xóa]
    H -- Không --> C
    B -- Xóa / Lưu mua sau / Bỏ chọn --> J[Cập nhật dòng]
    I --> J
    F --> K[Tính lại tóm tắt: tạm tính, giảm, ship, tổng]
    G --> K
    J --> K
    K --> L{Khách bấm Thanh toán?}
    L -- Chưa --> B
    L -- Có, có dòng được chọn --> M[UC08] --> Z([Kết thúc])
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as CartController
    participant S as CartService
    participant DB
    K->>FE: Bấm Thêm vào giỏ
    FE->>C: POST /api/cart/items {variantId, qty}
    C->>S: addItem(cartKey, variantId, qty)
    S->>DB: findVariant(variantId)
    alt qty vượt tồn
        S-->>C: InsufficientStockException(available)
        C-->>FE: 409 + số còn lại
    else Đủ hàng
        S->>DB: upsert cart_item
        S->>S: calcSummary() giá lấy từ DB
        S-->>C: CartDTO
        C-->>FE: 200
        FE-->>K: Toast Đã thêm, badge giỏ cập nhật
    end
```

### 8.7 UC07 – Áp dụng mã giảm giá

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Nhập mã, bấm Áp dụng]
    B --> C{Mã tồn tại?}
    C -- Không --> X[Báo mã không đúng] --> Z([Kết thúc])
    C -- Có --> D{Còn hạn và còn lượt?}
    D -- Không --> Y[Báo hết hạn / hết lượt] --> Z
    D -- Có --> E{Tạm tính ≥ đơn tối thiểu?}
    E -- Không --> W[Báo còn thiếu bao nhiêu] --> Z
    E -- Có --> F[Tính tiền giảm, giới hạn giảm tối đa]
    F --> G[Gắn mã vào giỏ, cập nhật tổng] --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as CartController
    participant CP as CouponService
    participant CS as CartService
    participant DB
    K->>FE: Nhập HAQUA10
    FE->>C: POST /api/cart/coupon {code}
    C->>CS: getSelectedSubtotal(cartKey)
    C->>CP: validate(code, subtotal)
    CP->>DB: findByCode(code)
    alt Không hợp lệ
        CP-->>C: CouponInvalidException(reason)
        C-->>FE: 422 + lý do
    else Hợp lệ
        CP-->>C: coupon
        C->>CS: attachCoupon(cartKey, coupon)
        CS-->>C: CartSummaryDTO
        C-->>FE: 200
        FE-->>K: Dòng Mã giảm giá −X₫
    end
```

### 8.8 UC08 – Đặt hàng và thanh toán

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Nhập người nhận, địa chỉ]
    B --> B2{Xuất hóa đơn công ty?}
    B2 -- Có --> B3[Nhập MST, tên công ty, email HĐ] --> C
    B2 -- Không --> C[Chọn vận chuyển]
    C --> D[Chọn thanh toán]
    D --> E[Bấm Đặt hàng]
    E --> F{Dữ liệu form hợp lệ?}
    F -- Không --> B
    F -- Có --> G{Giá, tồn kho, mã giảm còn đúng?}
    G -- Không --> H[Rollback, báo dòng thay đổi, về giỏ] --> Z([Kết thúc])
    G -- Có --> I[Trừ tồn, tạo đơn PENDING, xóa dòng khỏi giỏ]
    I --> J{Phương thức thanh toán}
    J -- COD / nhận tại cửa hàng --> K[Màn Đặt hàng thành công]
    J -- QR --> L[Hiện mã QR + nội dung CK]
    J -- Thẻ / ví / trả góp --> M[Chuyển sang cổng thanh toán]
    L --> N{Nhận tiền trong 30 phút?}
    M --> N
    N -- Có --> O[PAID, đơn CONFIRMED] --> K
    N -- Không --> P[Hủy đơn, hoàn tồn kho] --> Z
    K --> Q[Gửi SMS + email xác nhận] --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as CheckoutController
    participant O as OrderService
    participant I as InventoryService
    participant P as PaymentService
    participant G as Cổng thanh toán
    participant N as NotificationService
    participant DB
    K->>FE: Bấm Đặt hàng
    FE->>C: POST /api/checkout (CheckoutRequest)
    C->>O: placeOrder(req)
    activate O
    Note over O,DB: @Transactional
    O->>DB: load giá biến thể, coupon
    O->>O: tính subtotal, discount, shippingFee, total
    O->>I: reserve(items)
    alt Hết hàng (OptimisticLock / stock < qty)
        I-->>O: exception
        O-->>C: rollback
        C-->>FE: 409 + dòng thay đổi
    else Đủ hàng
        O->>DB: save order, items, history, xóa cart_items
        deactivate O
        alt COD / nhận tại cửa hàng
            C-->>FE: 201 {orderCode}
        else QR / thẻ / ví / trả góp
            C->>P: createPayment(order)
            P->>G: tạo giao dịch
            G-->>P: qrData hoặc redirectUrl
            C-->>FE: 201 {orderCode, qrData | redirectUrl}
            G->>C: POST /api/payments/webhook (ký số)
            C->>P: handleCallback()
            P->>DB: payment SUCCESS, order PAID + CONFIRMED
        end
        O-)N: sendOrderConfirmation(order) sau commit
        FE-->>K: Màn Đặt hàng thành công
    end
```

### 8.9 UC09 – Tra cứu đơn hàng

```mermaid
flowchart TD
    A([Bắt đầu]) --> B{Đã đăng nhập?}
    B -- Có --> C[Hiển danh sách đơn của tôi] --> F
    B -- Không --> D[Nhập mã đơn + SĐT]
    D --> E{Khớp cả hai?}
    E -- Không --> X[Không tìm thấy đơn] --> Z([Kết thúc])
    E -- Có --> F[Hiển trạng thái, dòng thời gian, sản phẩm]
    F --> G{Đơn PENDING và khách muốn hủy?}
    G -- Có --> H[Hủy đơn, hoàn tồn] --> Z
    G -- Không --> Z
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE
    participant C as CheckoutController
    participant O as OrderService
    participant DB
    K->>FE: Nhập mã đơn, SĐT
    FE->>C: GET /api/orders/lookup?code=&phone=
    Note over C: Rate limit 10 lần/phút/IP
    C->>O: lookup(code, phone)
    O->>DB: findByCodeAndPhone()
    alt Không thấy
        O-->>C: empty
        C-->>FE: 404
    else Thấy
        O->>DB: lịch sử trạng thái
        O-->>C: OrderTrackingDTO (SĐT, địa chỉ đã che)
        C-->>FE: 200
        FE-->>K: Trạng thái đơn
    end
```

### 8.10 UC10 – Đánh giá sản phẩm

```mermaid
flowchart TD
    A([Bắt đầu]) --> B{Đã đăng nhập?}
    B -- Không --> C[UC02 Đăng nhập] --> B
    B -- Có --> D{Có đơn COMPLETED chứa sản phẩm?}
    D -- Không --> E[Báo chỉ khách đã mua mới đánh giá] --> Z([Kết thúc])
    D -- Có --> F{Đã đánh giá trước đó?}
    F -- Có --> G[Mở đánh giá cũ để sửa]
    F -- Không --> H[Form mới]
    G --> I[Chọn sao, viết nội dung, gửi]
    H --> I
    I --> J[Lưu, tính lại điểm trung bình] --> Z
```

```mermaid
sequenceDiagram
    actor K as Thành viên
    participant FE
    participant C as ProductController
    participant R as ReviewService
    participant DB
    K->>FE: Gửi đánh giá (stars, content)
    FE->>C: POST /api/products/{id}/reviews (JWT)
    C->>R: create(userId, productId, req)
    R->>DB: tìm order_item COMPLETED của user cho sản phẩm
    alt Chưa mua
        R-->>C: ForbiddenException
        C-->>FE: 403
    else Đã mua
        R->>DB: upsert review
        R->>DB: cập nhật rating_avg, review_count
        R-->>C: ReviewDTO
        C-->>FE: 201
        FE-->>K: Hiển đánh giá + nhãn Đã mua hàng
    end
```

### 8.11 UC11 – Chat với trợ lý AI

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Mở widget, bot chào + câu hỏi nhanh]
    B --> C[Khách gửi tin]
    C --> D{Hội thoại đang do nhân viên xử lý?}
    D -- Có --> E[Chuyển tin cho nhân viên] --> C
    D -- Không --> F{Khách yêu cầu gặp nhân viên hoặc khớp quy tắc chuyển?}
    F -- Có --> G[WAITING_STAFF, báo khách đang chờ] --> C
    F -- Không --> H{Hỏi về đơn hàng?}
    H -- Có --> I{Đã có mã đơn + SĐT khớp?}
    I -- Chưa --> J[Bot hỏi mã đơn + SĐT] --> C
    I -- Rồi --> K[Trả trạng thái đơn] --> C
    H -- Không --> L[Lấy ngữ cảnh: sản phẩm, chính sách, FAQ]
    L --> M[Gọi LLM]
    M --> N{Trả lời trong 15 giây?}
    N -- Không --> O[Câu xin lỗi + nút gặp nhân viên] --> C
    N -- Có --> P[Hiển câu trả lời + thẻ sản phẩm]
    P --> Q{Khách bấm thêm vào giỏ?}
    Q -- Có --> R[UC06, đánh dấu kênh CHATBOT] --> C
    Q -- Không --> S{Khách hỏi tiếp?}
    S -- Có --> C
    S -- Không --> Z([Kết thúc])
```

```mermaid
sequenceDiagram
    actor K as Khách
    participant FE as ChatWidget
    participant C as ChatController
    participant B as ChatbotService
    participant KR as KnowledgeRetriever
    participant L as Dịch vụ LLM
    participant DB
    K->>FE: Tư vấn laptop dưới 20 triệu
    FE->>C: POST /api/chat/messages {conversationId, text}
    C->>B: reply(conversationId, text)
    B->>DB: lưu tin USER, đọc trạng thái hội thoại + config
    alt Trạng thái STAFF
        B-)FE: đẩy tin cho nhân viên qua WebSocket
    else Trạng thái AI
        B->>KR: retrieve(text)
        KR->>DB: sản phẩm khớp (giá, tồn thật), chính sách, FAQ
        KR-->>B: ngữ cảnh
        B->>L: complete(systemPrompt từ config + ngữ cảnh, lịch sử)
        L-->>B: câu trả lời + productIds
        B->>DB: kiểm productIds có thật, lưu tin BOT
        B-->>C: ChatResponse(text, productCards)
        C-->>FE: 200
        FE-->>K: Trả lời + thẻ sản phẩm
    end
```

### 8.12 UC12 – Bảng điều khiển thống kê

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Mở /admin]
    B --> C[Chọn khoảng 7 / 14 / 30 ngày]
    C --> D[Tính KPI kỳ này và kỳ trước]
    D --> E[Hiển KPI, biểu đồ doanh thu, danh mục, chatbot, đơn gần đây, bán chạy, sắp hết hàng]
    E --> F{Thao tác tiếp}
    F -- Đổi khoảng --> C
    F -- Bấm cột biểu đồ --> G[Hiển doanh thu ngày đó] --> F
    F -- Xuất báo cáo --> H[Tải file Excel] --> Z([Kết thúc])
    F -- Rời trang --> Z
```

```mermaid
sequenceDiagram
    actor A as QTV
    participant FE
    participant C as DashboardController
    participant S as DashboardService
    participant DB
    A->>FE: Chọn 14 ngày
    FE->>C: GET /api/admin/dashboard?range=14 (ROLE_ADMIN)
    C->>S: summary(14)
    par Song song
        S->>DB: doanh thu theo ngày (kỳ này + kỳ trước)
    and
        S->>DB: doanh thu theo danh mục
    and
        S->>DB: số liệu chatbot hôm nay
    and
        S->>DB: đơn gần đây, top bán chạy, tồn ≤ ngưỡng
    end
    S-->>C: DashboardDTO
    C-->>FE: 200
    FE-->>A: Vẽ KPI và biểu đồ
```

### 8.13 UC13 – Quản lý sản phẩm

```mermaid
flowchart TD
    A([Bắt đầu]) --> B{Thao tác}
    B -- Nhập Excel --> C[Tải file theo mẫu]
    C --> D[Đọc từng dòng, kiểm tra]
    D --> E[Lưu dòng hợp lệ vào DRAFT, báo dòng lỗi] --> Z([Kết thúc])
    B -- Thêm / Sửa --> F[Mở panel, nhập thông tin, ảnh, SEO]
    F --> G{Lưu nháp hay Đăng bán?}
    G -- Lưu nháp --> H[Kiểm tra tối thiểu: tên, danh mục]
    G -- Đăng bán --> I[Kiểm tra đầy đủ: giá ≤ giá gốc, SKU duy nhất, có ảnh + alt]
    H --> J{Hợp lệ?}
    I --> J
    J -- Không --> F
    J -- Có --> K[Lưu, chấm lại điểm SEO]
    K --> L{Tồn kho = 0?}
    L -- Có --> M[Trạng thái OUT_OF_STOCK]
    L -- Không --> N[Trạng thái theo lựa chọn]
    M --> O[Xóa cache trang, cập nhật sitemap]
    N --> O --> Z
```

```mermaid
sequenceDiagram
    actor A as QTV
    participant FE
    participant C as AdminProductController
    participant P as ProductService
    participant SEO as SeoService
    participant ST as FileStorage
    participant DB
    A->>FE: Tải ảnh
    FE->>C: POST /api/admin/uploads (multipart)
    C->>ST: lưu, chuyển WebP, kiểm ≤ 300 KB
    ST-->>FE: url
    A->>FE: Bấm Đăng bán
    FE->>C: PUT /api/admin/products/{id} (ProductForm)
    C->>P: update(id, form)
    P->>P: validate (giá, SKU, ảnh, alt)
    alt Lỗi
        P-->>C: ValidationException(fieldErrors)
        C-->>FE: 400 + lỗi từng ô
    else Hợp lệ
        P->>SEO: score(seoMeta, product)
        SEO-->>P: điểm + checklist
        P->>DB: save product, variants, images, seo
        opt Slug đổi
            P->>DB: lưu redirect 301 slug cũ
        end
        P-)P: phát ProductChangedEvent (xóa cache, sitemap, đồng bộ chatbot)
        P-->>C: ProductAdminDTO
        C-->>FE: 200
    end
```

### 8.14 UC14 – Tối ưu SEO sản phẩm

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Nhập từ khóa chính]
    B --> C{Slug đã sửa tay?}
    C -- Chưa --> D[Tự sinh slug từ tên]
    C -- Rồi --> E[Giữ slug]
    D --> F[Nhập meta title, meta description]
    E --> F
    F --> G[Đếm ký tự, cập nhật xem trước Google]
    G --> H[Chấm điểm theo checklist]
    H --> I{QTV hài lòng?}
    I -- Chưa --> F
    I -- Rồi --> J{Slug trùng?}
    J -- Có --> K[Báo lỗi slug] --> F
    J -- Không --> L[Lưu cùng sản phẩm UC13] --> Z([Kết thúc])
```

```mermaid
sequenceDiagram
    actor A as QTV
    participant FE as Panel SEO (Angular)
    participant C as AdminProductController
    participant SEO as SeoService
    participant DB
    A->>FE: Gõ từ khóa, title, description
    FE->>FE: đếm ký tự, chấm điểm tạm, vẽ xem trước (không gọi API)
    FE->>C: GET /api/admin/seo/slug-available?slug=
    C->>SEO: isSlugAvailable(slug, productId)
    SEO->>DB: existsBySlugAndIdNot()
    SEO-->>FE: true / false
    A->>FE: Lưu sản phẩm
    Note over FE,DB: Tiếp tục như sequence UC13, server chấm lại điểm
```

### 8.15 UC15 – Quản lý đơn hàng

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Lọc theo tab trạng thái, chọn đơn]
    B --> C[Xem chi tiết đơn]
    C --> D{Thao tác}
    D -- Chuyển bước --> E{Chuyển đổi hợp lệ?}
    E -- Không --> F[Báo lỗi] --> C
    E -- Có --> G[Cập nhật trạng thái, ghi lịch sử]
    G --> H{Đã COMPLETED?}
    H -- Có --> I[COD đánh dấu PAID, cộng điểm HaQua Xanh]
    H -- Không --> J[Thông báo khách]
    I --> J --> Z([Kết thúc])
    D -- Hủy đơn --> K{Trạng thái trước SHIPPING?}
    K -- Không --> F
    K -- Có --> L[Nhập lý do, CANCELLED, hoàn tồn, hoàn lượt mã]
    L --> M{Đã thanh toán online?}
    M -- Có --> N[Tạo yêu cầu hoàn tiền] --> J
    M -- Không --> J
    D -- In phiếu / Xuất HĐĐT / Xuất Excel --> O[Sinh file / gọi nhà cung cấp HĐĐT] --> Z
```

```mermaid
sequenceDiagram
    actor NV as Nhân viên
    participant FE
    participant C as AdminOrderController
    participant O as OrderService
    participant I as InventoryService
    participant N as NotificationService
    participant DB
    NV->>FE: Bấm Xác nhận đơn
    FE->>C: POST /api/admin/orders/{id}/advance
    C->>O: changeStatus(id, next, staff)
    O->>DB: findById (lock)
    O->>O: OrderStatus.next() hợp lệ?
    alt Không hợp lệ (đơn đã đổi bởi người khác)
        O-->>C: IllegalStateTransition
        C-->>FE: 409, tải lại đơn
    else Hợp lệ
        O->>DB: cập nhật status + ORDER_STATUS_HISTORY
        O-)N: gửi SMS/email trạng thái mới
        O-->>C: OrderDetailDTO
        C-->>FE: 200
    end
    NV->>FE: Bấm Hủy đơn + lý do
    FE->>C: POST /api/admin/orders/{id}/cancel
    C->>O: cancel(id, reason, staff)
    O->>I: release(order)
    I->>DB: cộng lại tồn kho
    O->>DB: CANCELLED, hoàn used_count mã giảm
    C-->>FE: 200
```

### 8.16 UC16 – Tiếp quản hội thoại chatbot

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Xem danh sách hội thoại + nhãn]
    B --> C[Chọn hội thoại, đọc lịch sử]
    C --> D{Cần can thiệp?}
    D -- Không --> Z([Kết thúc])
    D -- Có --> E{Đã có nhân viên khác tiếp quản?}
    E -- Có --> F[Chỉ xem, hiện tên người xử lý] --> Z
    E -- Không --> G[Tiếp quản: STAFF, AI ngừng]
    G --> H[Nhắn tin với khách]
    H --> I{Xong?}
    I -- Chưa --> H
    I -- Trả cho AI --> J[Trạng thái AI] --> Z
    I -- Đóng --> K[CLOSED, mời khách chấm CSAT] --> Z
```

```mermaid
sequenceDiagram
    actor NV as Nhân viên
    participant AFE as Admin FE
    participant C as AdminChatbotController
    participant B as ChatbotService
    participant WS as WebSocket (STOMP)
    participant KFE as ChatWidget của khách
    participant DB
    NV->>AFE: Bấm Tiếp quản
    AFE->>C: POST /api/admin/conversations/{id}/takeover
    C->>B: takeOver(id, staff)
    B->>DB: UPDATE status=STAFF, assigned_staff_id WHERE assigned_staff_id IS NULL
    alt 0 dòng cập nhật
        B-->>AFE: 409 đã có người tiếp quản
    else Thành công
        B->>WS: publish /topic/conv/{id} "Nhân viên đã tham gia"
        WS-->>KFE: hiển thông báo
        NV->>AFE: Gõ tin
        AFE->>C: POST /api/admin/conversations/{id}/messages
        C->>B: staffReply(id, text)
        B->>DB: lưu tin STAFF
        B->>WS: publish tin
        WS-->>KFE: khách nhận realtime
    end
```

### 8.17 UC17 – Cấu hình chatbot AI

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Tải cấu hình hiện tại]
    B --> C[Sửa tên, giọng điệu, nguồn kiến thức, quy tắc chuyển, hướng dẫn]
    C --> D[Bấm Lưu cấu hình]
    D --> E{Hợp lệ? tên không rỗng, hướng dẫn trong giới hạn}
    E -- Không --> C
    E -- Có --> F[Lưu, xóa cache config]
    F --> G[Tin nhắn kế tiếp dùng cấu hình mới] --> Z([Kết thúc])
```

```mermaid
sequenceDiagram
    actor A as QTV
    participant FE
    participant C as AdminChatbotController
    participant B as ChatbotService
    participant DB
    A->>FE: Mở Cấu hình trợ lý
    FE->>C: GET /api/admin/chatbot/config
    C->>B: getConfig()
    B->>DB: chatbot_config + knowledge_sources
    B-->>FE: ChatbotConfigDTO
    A->>FE: Sửa và bấm Lưu
    FE->>C: PUT /api/admin/chatbot/config
    C->>B: saveConfig(form)
    B->>DB: update config, bật/tắt nguồn
    B->>B: @CacheEvict("chatbotConfig")
    B-->>C: ok
    C-->>FE: 200, toast Đã lưu
```

### 8.18 UC18–UC22 – Mẫu CRUD quản trị dùng chung

Danh mục, mã giảm giá, khách hàng, bài viết và tài khoản cá nhân đều theo cùng một mẫu; chỉ khác bước kiểm tra nghiệp vụ (ghi trong bảng UC18–UC22 ở mục 7).

```mermaid
flowchart TD
    A([Bắt đầu]) --> B[Xem danh sách, tìm, lọc, phân trang]
    B --> C{Thao tác}
    C -- Thêm / Sửa --> D[Nhập form]
    D --> E{Hợp lệ và đúng quy tắc riêng?}
    E -- Không --> D
    E -- Có --> F[Lưu] --> B
    C -- Xóa / Khóa --> G{Đang được tham chiếu?}
    G -- Có --> H[Chặn xóa, cho ẩn/khóa] --> B
    G -- Không --> I[Xác nhận rồi xóa] --> B
    C -- Xong --> Z([Kết thúc])
```

```mermaid
sequenceDiagram
    actor A as QTV
    participant FE
    participant C as AdminXxxController
    participant S as XxxService
    participant DB
    A->>FE: Lưu form
    FE->>C: POST hoặc PUT /api/admin/xxx
    C->>C: @Valid DTO, @PreAuthorize(hasRole ADMIN)
    C->>S: save(dto)
    S->>S: quy tắc riêng (VD: code mã giảm duy nhất, slug danh mục duy nhất)
    S->>DB: save()
    S-->>C: XxxDTO
    C-->>FE: 200 / 201
    FE-->>A: Cập nhật bảng
```
