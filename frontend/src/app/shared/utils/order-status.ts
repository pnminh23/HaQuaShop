export const STATUS_LABEL: Record<string, string> = {
  PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', PACKING: 'Đang đóng gói', SHIPPING: 'Đang giao', COMPLETED: 'Hoàn tất', CANCELLED: 'Đã hủy',
};

export const PAYMENT_METHOD_LABEL: Record<string, string> = {
  COD: 'COD (khi nhận hàng)', QR: 'Chuyển khoản QR', EWALLET: 'Ví điện tử', CARD: 'Thẻ Visa/Mastercard', INSTALLMENT: 'Trả góp 0%',
};
