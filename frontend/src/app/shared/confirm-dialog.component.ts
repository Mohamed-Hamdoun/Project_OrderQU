import { Component, inject } from '@angular/core';
import { ConfirmService } from '../core/confirm.service';
import { STRINGS } from '../core/strings';

@Component({
  selector: 'app-confirm-dialog',
  template: `
    @if (state(); as dialog) {
      <div class="overlay" (click)="close(false)">
        <div
          class="dialog dialog-sm"
          role="alertdialog"
          aria-modal="true"
          (click)="$event.stopPropagation()"
        >
          <div class="dialog-header">
            <div>
              <div class="dialog-title">{{ dialog.title }}</div>
            </div>
          </div>
          <div class="dialog-body">
            <p style="color: var(--ink-700)">{{ dialog.message }}</p>
          </div>
          <div class="dialog-footer">
            <button type="button" class="btn btn-secondary" (click)="close(false)">
              {{ dialog.cancelLabel || t.common.cancel }}
            </button>
            <button
              type="button"
              class="btn"
              [class.btn-primary]="!dialog.danger"
              [class.btn-danger]="dialog.danger"
              (click)="close(true)"
            >
              {{ dialog.confirmLabel || t.common.confirm }}
            </button>
          </div>
        </div>
      </div>
    }
  `
})
export class ConfirmDialogComponent {
  private readonly service = inject(ConfirmService);
  readonly state = this.service.state;
  readonly t = STRINGS;

  close(value: boolean): void {
    this.service.close(value);
  }
}
