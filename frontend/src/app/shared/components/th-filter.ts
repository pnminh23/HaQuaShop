import { ChangeDetectionStrategy, Component, input, model } from '@angular/core';

export interface FilterOption { value: string; label: string }

/** Tiêu đề cột kèm bộ lọc ngay trên header bảng: `<th appFilter label="Trạng thái" [options]="..." [(value)]="x">`. */
@Component({
  selector: 'th[appFilter]',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<select [attr.aria-label]="'Lọc theo ' + label()" [class.on]="!!value()" (change)="value.set($any($event.target).value)">
    <option value="" [selected]="!value()">{{ label() }}</option>
    @for (o of options(); track o.value) { <option [value]="o.value" [selected]="o.value === value()">{{ o.label }}</option> }
  </select>`,
  styles: `
    select { appearance: none; height: 34px; max-width: 180px; border: 1px solid transparent; border-radius: 8px; padding: 0 30px 0 10px; margin-left: -10px;
      font: inherit; font-weight: 700; color: inherit; cursor: pointer; background: transparent url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath d='M2.5 4.5 6 8l3.5-3.5' fill='none' stroke='%235b665e' stroke-width='1.6' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E") no-repeat right 10px center;
      transition: background-color .15s, border-color .15s;
      &:hover { background-color: var(--green-50); border-color: var(--border); }
      &:focus-visible { outline: 2px solid var(--green-600); outline-offset: 1px; }
      &.on { background-color: var(--green-100); border-color: var(--green-200); color: var(--green-700); } }
    option { font-weight: 500; color: var(--ink); }
  `,
})
export class ThFilter {
  readonly label = input.required<string>();
  readonly options = input.required<FilterOption[]>();
  readonly value = model('');
}
