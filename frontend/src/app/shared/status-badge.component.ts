import { Component, computed, input } from '@angular/core';
import { TicketStatus } from '../core/models';
import { STRINGS } from '../core/strings';

@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="cssClass()">{{ label() }}</span>`
})
export class StatusBadgeComponent {
  readonly status = input.required<TicketStatus>();

  readonly label = computed(() => STRINGS.status[this.status()]);

  readonly cssClass = computed(() => {
    switch (this.status()) {
      case 'WAITING':
        return 'badge badge-waiting';
      case 'IN_PROGRESS':
        return 'badge badge-progress';
      case 'COMPLETED':
        return 'badge badge-completed';
      default:
        return 'badge badge-cancelled';
    }
  });
}
