import { isPlatformBrowser } from '@angular/common';
import { ChangeDetectionStrategy, Component, PLATFORM_ID, computed, effect, inject, input, output, signal, untracked } from '@angular/core';
import { QrPayment } from '../../core/models/cart.model';
import { OrderService } from '../../core/services/order.service';
import { VndPipe } from '../pipes/vnd.pipe';

type State = 'waiting' | 'paid' | 'cancelled' | 'expired';

/** Bằng thời gian server chờ thêm trước khi hủy đơn: khoản trả sát giờ vẫn được báo trên màn hình. */
const GRACE_SECONDS = 600;

/** Khung VietQR của đơn chuyển khoản: hỏi trạng thái mỗi 5 giây cho tới khi trả xong, hủy hoặc hết hạn. */
@Component({
  selector: 'app-sepay-qr',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [VndPipe],
  template: `
    @if (state() === 'waiting') {
      @if (qr().testMode) { <p class="test">CHẾ ĐỘ THỬ NGHIỆM – không chuyển tiền thật</p> }
      <img [src]="qr().imageUrl" alt="Mã VietQR chuyển khoản cho đơn {{ orderCode() }}" width="240" height="240" />
      <dl>
        <div><dt>Ngân hàng</dt><dd>{{ qr().bank }}</dd></div>
        <div><dt>Số tài khoản</dt><dd>{{ qr().accountNumber }}</dd></div>
        <div><dt>Chủ tài khoản</dt><dd>{{ qr().accountName }}</dd></div>
        <div><dt>Số tiền</dt><dd>{{ qr().amount | vnd }}</dd></div>
        <div><dt>Nội dung</dt><dd>{{ qr().content }}</dd></div>
      </dl>
    }
    <p class="state" [class.ok]="state() === 'paid'" [class.bad]="state() === 'cancelled' || state() === 'expired'" role="status">
      @switch (state()) {
        @case ('paid') { ✓ Đã nhận thanh toán }
        @case ('cancelled') { Đơn đã bị hủy }
        @case ('expired') { Mã đã hết hạn }
        @default { Đang chờ thanh toán }
      }
    </p>
    @if (state() === 'waiting') { <small class="muted">Mã còn hiệu lực {{ countdown() }}</small> }
    @if (state() === 'expired') { <small class="muted">Nếu bạn vừa chuyển khoản, vui lòng chờ vài phút để hệ thống ghi nhận.</small> }
  `,
  styles: `
    :host { display: flex; flex-direction: column; align-items: center; gap: 10px; width: 100%; padding: 16px; border: 1px solid var(--border); border-radius: 16px; background: var(--green-50); }
    p { margin: 0; }
    .test { font-weight: 700; font-size: 13px; padding: 6px 12px; border-radius: 8px; background: #fff3cd; color: #7a5b00; }
    img { max-width: 100%; height: auto; background: #fff; border-radius: 12px; }
    dl { margin: 0; width: 100%; max-width: 360px; display: flex; flex-direction: column; gap: 6px; }
    dl div { display: flex; justify-content: space-between; gap: 12px; }
    dd { margin: 0; font-weight: 600; text-align: right; word-break: break-all; }
    .state { font-weight: 600; }
    .ok { color: var(--green-700); font-size: 18px; }
    .bad { color: var(--danger); }
  `,
})
export class SepayQr {
  readonly qr = input.required<QrPayment>();
  readonly orderCode = input.required<string>();
  readonly phone = input('');
  readonly paid = output<void>();

  private readonly orders = inject(OrderService);
  private readonly browser = isPlatformBrowser(inject(PLATFORM_ID));

  protected readonly state = signal<State>('waiting');
  private readonly left = signal(0);
  protected readonly countdown = computed(() => {
    const s = this.left();
    return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
  });

  constructor() {
    // chạy lại khi đổi sang đơn khác (trang tra cứu dùng lại component)
    effect((onCleanup) => {
      const code = this.orderCode();
      const expiresAt = Date.parse(untracked(this.qr).expiresAt);
      const secondsLeft = () => Math.max(0, Math.ceil((expiresAt - Date.now()) / 1000));
      untracked(() => {
        this.state.set('waiting');
        this.left.set(secondsLeft());
      });
      if (!this.browser) return;

      let ticks = 0;
      let stopped = false;
      const stop = () => {
        stopped = true;
        clearInterval(timer);
      };
      const check = () => {
        this.orders.paymentStatus(code, untracked(this.phone)).subscribe({
          next: (r) => {
            if (code !== untracked(this.orderCode) || this.state() === 'paid') return;
            if (r.paymentStatus === 'PAID') {
              stop();
              this.state.set('paid');
              this.paid.emit();
            } else if (r.status === 'CANCELLED') {
              stop();
              this.state.set(secondsLeft() === 0 ? 'expired' : 'cancelled');
            }
          },
          error: () => undefined, // lỗi mạng hoặc 429: lần sau hỏi tiếp
        });
      };
      const timer = setInterval(() => {
        if (stopped) return;
        const s = secondsLeft();
        this.left.set(s);
        if (s === 0 && this.state() === 'waiting') this.state.set('expired');
        if (++ticks % 5 === 0) check();
        if (Date.now() > expiresAt + GRACE_SECONDS * 1000) stop();
      }, 1000);
      onCleanup(stop);
    });
  }
}
