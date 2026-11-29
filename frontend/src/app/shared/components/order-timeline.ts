import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { OrderHistory, OrderStatus } from '../../core/models/order.model';
import { STATUS_LABEL } from '../utils/order-status';

const FLOW: OrderStatus[] = ['PENDING', 'CONFIRMED', 'PACKING', 'SHIPPING', 'COMPLETED'];

interface Step {
  status: string;
  label: string;
  state: 'done' | 'current' | 'todo' | 'cancelled';
  at: string | null;
  note: string | null;
}

/**
 * Thanh tiến trình đơn hàng: đủ 5 bước, bước chưa tới hiện mờ. Đơn đã hủy chỉ hiện các bước đã qua rồi tới "Đã hủy".
 * Khung rộng thì nằm ngang, khung hẹp (điện thoại) tự chuyển sang dọc.
 */
@Component({
  selector: 'app-order-timeline',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DatePipe],
  template: `
    <ol aria-label="Tiến trình đơn hàng">
      @for (s of steps(); track s.status; let i = $index) {
        <li [class]="s.state" [style.--i]="i" [attr.aria-current]="s.state === 'current' ? 'step' : null">
          <span class="dot" aria-hidden="true">{{ s.state === 'done' ? '✓' : s.state === 'cancelled' ? '✕' : i + 1 }}</span>
          <span class="text">
            <strong>{{ s.label }}</strong>
            @if (s.at) { <time [attr.datetime]="s.at">{{ s.at | date: 'dd/MM HH:mm' }}</time> }
            @if (s.note) { <small>{{ s.note }}</small> }
          </span>
        </li>
      }
    </ol>
  `,
  styles: `
    :host { display: block; container-type: inline-size; }
    ol { display: flex; margin: 0; padding: 0; list-style: none; }
    li { position: relative; flex: 1 1 0; min-width: 0; display: flex; flex-direction: column; align-items: center; gap: 8px; text-align: center;
      animation: fade-up var(--dur-slow) var(--ease-out) both; animation-delay: calc(var(--i, 0) * 70ms); }
    /* đoạn nối từ chấm của bước trước tới chấm của bước này */
    li:not(:first-child)::before { content: ''; position: absolute; top: 15px; right: calc(50% + 20px); width: calc(100% - 40px); height: 3px; border-radius: 2px; background: var(--border); }
    li.done::before, li.current::before { background: var(--green-600); }
    li.cancelled::before { background: var(--danger); }
    .dot { width: 32px; height: 32px; flex: none; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 700;
      background: var(--surface); border: 2px solid var(--border); color: var(--ink-3); }
    .done .dot { background: var(--green-600); border-color: var(--green-600); color: #fff; }
    .current .dot { border-color: var(--green-600); background: var(--green-100); color: var(--green-700); box-shadow: 0 0 0 5px rgba(62, 90, 67, .15); }
    .cancelled .dot { background: var(--danger); border-color: var(--danger); color: #fff; }
    .text { display: flex; flex-direction: column; gap: 2px; padding: 0 4px; line-height: 1.35; overflow-wrap: anywhere; }
    strong { font-size: 13px; }
    time, small { font-size: 12px; color: var(--ink-3); }
    .todo strong { color: var(--ink-3); font-weight: 500; }
    .current strong { color: var(--green-700); }
    .cancelled strong { color: var(--danger); }

    @container (max-width: 479px) {
      ol { flex-direction: column; gap: 18px; }
      li { flex: none; flex-direction: row; align-items: flex-start; gap: 12px; text-align: left; }
      /* dọc: đoạn nối vẽ từ bước trên xuống để dài theo đúng chiều cao chữ của bước đó */
      li:not(:first-child)::before { content: none; }
      li:not(:last-child)::after { content: ''; position: absolute; top: 36px; bottom: -14px; left: 15px; width: 3px; border-radius: 2px; background: var(--border); }
      li.done:not(:last-child)::after { background: var(--green-600); }
      li:has(+ .cancelled)::after { background: var(--danger) !important; }
      .text { padding: 0; min-height: 32px; justify-content: center; }
    }
  `,
})
export class OrderTimeline {
  readonly history = input.required<OrderHistory[]>();
  readonly status = input.required<OrderStatus>();

  protected readonly steps = computed<Step[]>(() => {
    const status = this.status();
    // mỗi trạng thái lấy lần ghi gần nhất
    const entries = new Map(this.history().map((h) => [h.toStatus, h]));
    const cancelled = status === 'CANCELLED';
    const flow: OrderStatus[] = cancelled ? [...FLOW.filter((s) => entries.has(s)), 'CANCELLED'] : FLOW;
    const current = flow.indexOf(status);
    return flow.map((s, i) => ({
      status: s,
      label: STATUS_LABEL[s] ?? s,
      state: s === 'CANCELLED' ? 'cancelled'
        : i < current || status === 'COMPLETED' ? 'done'
          : i === current ? 'current' : 'todo',
      at: entries.get(s)?.changedAt ?? null,
      note: entries.get(s)?.note ?? null,
    }));
  });
}
