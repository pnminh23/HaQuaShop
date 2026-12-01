import { ChangeDetectionStrategy, Component, ElementRef, computed, inject, input, model, signal } from '@angular/core';
import { isoDate } from '../../features/admin/dashboard-period';

const WEEKDAYS = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];

interface Cell { iso: string; day: number; outside: boolean; today: boolean; disabled: boolean }

/** Chọn ngày dạng lịch tiếng Việt, thay `<input type="date">`. `[(value)]` là yyyy-MM-dd, '' khi chưa chọn. */
@Component({
  selector: 'app-date-picker',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { '(document:click)': 'onDocClick($event)', '(keydown.escape)': 'close()' },
  template: `
    <button type="button" class="trigger" [class.open]="open()" aria-haspopup="dialog" [attr.aria-expanded]="open()" [attr.aria-label]="label() + ': ' + (display() || 'chưa chọn')" (click)="toggle()">
      <span [class.ph]="!value()">{{ display() || 'dd/mm/yyyy' }}</span>
      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="2" y="3" width="12" height="11" rx="2" /><path d="M2 6.5h12M5.5 1.5v3M10.5 1.5v3" /></svg>
    </button>
    @if (open()) {
      <div class="pop" role="dialog" [attr.aria-label]="'Chọn ' + label()" animate.enter="fade-down-in">
        <div class="head">
          <button type="button" class="nav" aria-label="Tháng trước" (click)="shift(-1)">‹</button>
          <strong>Tháng {{ view().getMonth() + 1 }}, {{ view().getFullYear() }}</strong>
          <button type="button" class="nav" aria-label="Tháng sau" [disabled]="nextDisabled()" (click)="shift(1)">›</button>
        </div>
        <div class="grid">
          @for (w of weekdays; track w) { <span class="wd">{{ w }}</span> }
          @for (c of cells(); track c.iso) {
            <button type="button" class="day" [class.out]="c.outside" [class.today]="c.today" [class.sel]="c.iso === value()" [disabled]="c.disabled" [attr.aria-label]="c.iso" [attr.aria-pressed]="c.iso === value()" (click)="pick(c.iso)">{{ c.day }}</button>
          }
        </div>
        <div class="foot"><button type="button" class="link" (click)="pick(todayIso)" [disabled]="!!max() && todayIso > max()">Hôm nay</button></div>
      </div>
    }
  `,
  styles: `
    :host { position: relative; display: inline-block; }
    .trigger { display: inline-flex; align-items: center; justify-content: space-between; gap: 12px; min-width: 150px; height: 40px; padding: 0 12px; border: 1px solid var(--border); border-radius: 10px; background: var(--surface); color: var(--ink); font: inherit; font-size: 14px; font-weight: 500; cursor: pointer; transition: border-color .15s, box-shadow .15s;
      svg { color: var(--ink-3); } .ph { color: var(--ink-3); }
      &:hover { border-color: var(--green-200); }
      &:focus-visible, &.open { outline: none; border-color: var(--green-600); box-shadow: 0 0 0 3px rgba(62, 90, 67, .15); } }
    .pop { position: absolute; z-index: 40; top: calc(100% + 6px); left: 0; width: 284px; padding: 14px; background: var(--surface); border: 1px solid var(--border); border-radius: 16px; box-shadow: 0 16px 40px rgba(44, 66, 49, .18); }
    .head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; strong { font-size: 15px; } }
    .nav { width: 32px; height: 32px; border: 0; border-radius: 8px; background: transparent; font-size: 20px; line-height: 1; color: var(--ink-2); cursor: pointer; &:hover:not(:disabled) { background: var(--green-50); } &:disabled { opacity: .3; cursor: default; } }
    .grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 2px; }
    .wd { text-align: center; font-size: 12px; font-weight: 600; color: var(--ink-3); padding: 4px 0 6px; }
    .day { height: 34px; border: 0; border-radius: 10px; background: transparent; font: inherit; font-size: 14px; color: var(--ink); cursor: pointer; transition: background-color .12s;
      &:hover:not(:disabled):not(.sel) { background: var(--green-50); }
      &.out { color: #aeb3a8; } &.today { font-weight: 700; box-shadow: inset 0 0 0 1.5px var(--green-200); }
      &.sel { background: var(--green-600); color: #fff; font-weight: 700; box-shadow: none; }
      &:disabled { color: #d0d3ca; cursor: not-allowed; }
      &:focus-visible { outline: 2px solid var(--green-600); outline-offset: 1px; } }
    .foot { display: flex; justify-content: center; margin-top: 10px; padding-top: 10px; border-top: 1px solid var(--border); }
    .link { border: 0; background: none; color: var(--green-700); font: inherit; font-size: 14px; font-weight: 600; cursor: pointer; &:disabled { opacity: .4; cursor: default; } }
  `,
})
export class DatePicker {
  readonly value = model('');
  readonly max = input('');
  readonly label = input('ngày');

  protected readonly weekdays = WEEKDAYS;
  protected readonly todayIso = isoDate(new Date());
  protected readonly open = signal(false);
  protected readonly view = signal(new Date());
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  protected readonly display = computed(() => {
    const [y, m, d] = this.value().split('-');
    return y && m && d ? `${d}/${m}/${y}` : '';
  });

  protected readonly nextDisabled = computed(() => {
    const max = this.max();
    const v = this.view();
    return !!max && isoDate(new Date(v.getFullYear(), v.getMonth() + 1, 1)) > max;
  });

  protected readonly cells = computed<Cell[]>(() => {
    const v = this.view();
    const first = new Date(v.getFullYear(), v.getMonth(), 1);
    const offset = (first.getDay() + 6) % 7; // tuần bắt đầu từ thứ Hai
    const max = this.max();
    return Array.from({ length: 42 }, (_, i) => {
      const d = new Date(v.getFullYear(), v.getMonth(), 1 - offset + i);
      const iso = isoDate(d);
      return { iso, day: d.getDate(), outside: d.getMonth() !== v.getMonth(), today: iso === this.todayIso, disabled: !!max && iso > max };
    });
  });

  protected toggle(): void {
    if (!this.open()) {
      const cur = this.value() ? new Date(this.value() + 'T00:00:00') : new Date();
      this.view.set(new Date(cur.getFullYear(), cur.getMonth(), 1));
    }
    this.open.update((o) => !o);
  }

  protected close(): void { this.open.set(false); }

  protected shift(n: number): void {
    const v = this.view();
    this.view.set(new Date(v.getFullYear(), v.getMonth() + n, 1));
  }

  protected pick(iso: string): void {
    this.value.set(iso);
    this.close();
  }

  protected onDocClick(e: Event): void {
    if (this.open() && !this.host.nativeElement.contains(e.target as Node)) this.close();
  }
}
