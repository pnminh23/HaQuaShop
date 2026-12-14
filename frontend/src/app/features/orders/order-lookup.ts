import { DialogService } from '../../core/services/dialog.service';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { OrderTracking } from '../../core/models/order.model';
import { AuthService } from '../../core/services/auth.service';
import { OrderService } from '../../core/services/order.service';
import { SeoService } from '../../core/services/seo.service';
import { OrderTimeline } from '../../shared/components/order-timeline';
import { SepayQr } from '../../shared/components/sepay-qr';
import { ToastService } from '../../core/services/toast.service';
import { VndPipe } from '../../shared/pipes/vnd.pipe';
import { PAYMENT_METHOD_LABEL, STATUS_LABEL } from '../../shared/utils/order-status';

/** UC09 – tra cứu đơn bằng mã đơn + SĐT; thành viên xem danh sách đơn của mình. */
@Component({
  selector: 'app-order-lookup',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [FormsModule, VndPipe, DatePipe, OrderTimeline, SepayQr],
  templateUrl: './order-lookup.html',
  styleUrl: './order-lookup.scss',
})
export class OrderLookup {
  private readonly dialog = inject(DialogService);
  private readonly orders = inject(OrderService);
  private readonly toast = inject(ToastService);
  protected readonly auth = inject(AuthService);

  protected code = inject(ActivatedRoute).snapshot.queryParamMap.get('code') ?? '';
  protected phone = '';
  protected readonly order = signal<OrderTracking | null>(null);
  protected readonly mine = signal<OrderTracking[]>([]);
  protected readonly error = signal('');
  protected readonly label = (s: string) => STATUS_LABEL[s] ?? s;
  protected readonly payLabel = (m: string) => PAYMENT_METHOD_LABEL[m] ?? m;

  /** In hoá đơn: trình duyệt cho phép lưu thành PDF; CSS @media print chỉ giữ lại khung kết quả. */
  protected print(): void {
    window.print();
  }

  constructor() {
    inject(SeoService).set('Tra cứu đơn hàng | HaQua');
    if (this.auth.isLoggedIn()) {
      this.loadMine();
      if (this.code) this.search(); // vào từ trang đặt hàng thành công: chủ đơn xem được ngay
    }
  }

  protected search(): void {
    this.error.set('');
    // Angular tắt kiểm tra `required` của trình duyệt nên phải tự kiểm tra
    const missing = !this.code.trim()
      ? 'Vui lòng nhập mã đơn hàng'
      : !this.phone.trim() && !this.auth.isLoggedIn() ? 'Vui lòng nhập số điện thoại đặt hàng' : '';
    if (missing) {
      this.order.set(null);
      this.error.set(missing);
      return;
    }
    this.orders.lookup(this.code.trim(), this.phone.trim()).subscribe({
      next: (o) => this.order.set(o),
      error: (e) => {
        this.order.set(null);
        this.error.set(
          e.status === 429 ? e.error.detail
            : !this.phone.trim() ? 'Không tìm thấy đơn trong tài khoản của bạn. Hãy nhập số điện thoại đặt hàng.'
              : 'Không tìm thấy đơn hàng. Kiểm tra lại mã đơn và số điện thoại.',
        );
      },
    });
  }

  /** Tiền đã về: tải lại đơn để cập nhật tiến trình. */
  protected onPaid(o: OrderTracking): void {
    this.toast.show(`Đã nhận thanh toán đơn ${o.code}`);
    this.orders.lookup(o.code, this.phone.trim()).subscribe((fresh) => this.order.set(fresh));
    if (this.auth.isLoggedIn()) this.loadMine();
  }

  private loadMine(): void {
    this.orders.mine().subscribe((l) => this.mine.set(l));
  }

  protected async cancel(o: OrderTracking): Promise<void> {
    if (!(await this.dialog.confirm({ message: 'Bạn chắc chắn muốn hủy đơn này?', confirmLabel: 'Hủy đơn', cancelLabel: 'Giữ đơn', danger: true }))) return;
    this.error.set('');
    this.orders.cancel(o.code, this.phone.trim()).subscribe({
      next: (r) => {
        this.order.set(r);
        if (this.auth.isLoggedIn()) this.loadMine(); // cập nhật trạng thái trong danh sách
      },
      error: (e) => this.error.set(e.error?.detail ?? 'Không hủy được đơn'),
    });
  }
}
