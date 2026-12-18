import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';
import { errorMessage } from '../../core/api-error';
import { ConfirmService } from '../../core/confirm.service';
import { DashboardService } from '../../core/dashboard.service';
import { DashboardStats, QueueTicket, TicketStatus } from '../../core/models';
import { QueueService } from '../../core/queue.service';
import { STRINGS, fill } from '../../core/strings';
import { ToastService } from '../../core/toast.service';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { QueueFormComponent } from './queue-form.component';

@Component({
  selector: 'app-queue',
  imports: [DatePipe, StatusBadgeComponent, QueueFormComponent],
  templateUrl: './queue.component.html',
  styleUrl: './queue.component.scss'
})
export class QueueComponent implements OnInit {
  private readonly queueService = inject(QueueService);
  private readonly dashboardService = inject(DashboardService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly searchChanges = new Subject<string>();

  readonly t = STRINGS;
  readonly statuses: TicketStatus[] = ['WAITING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];
  readonly pageSize = 10;

  readonly rows = signal<QueueTicket[]>([]);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly page = signal(0);
  readonly status = signal<TicketStatus | ''>('');
  readonly date = signal(this.localToday());
  readonly search = signal('');
  readonly loading = signal(true);
  readonly current = signal<QueueTicket | null>(null);
  readonly stats = signal<DashboardStats | null>(null);
  readonly calling = signal(false);
  readonly busyId = signal<number | null>(null);
  readonly formOpen = signal(false);

  readonly rangeLabel = computed(() => {
    const from = this.total() === 0 ? 0 : this.page() * this.pageSize + 1;
    const to = Math.min(this.total(), (this.page() + 1) * this.pageSize);
    return fill(this.t.common.showing, { from, to, total: this.total() });
  });

  ngOnInit(): void {
    this.searchChanges.pipe(debounceTime(300), distinctUntilChanged()).subscribe((value) => {
      this.search.set(value);
      this.page.set(0);
      this.loadTickets();
    });
    this.loadTickets();
    this.loadCurrent();
  }

  loadTickets(): void {
    this.loading.set(true);
    this.queueService
      .list({
        status: this.status(),
        date: this.date(),
        search: this.search(),
        page: this.page(),
        size: this.pageSize
      })
      .subscribe({
        next: (response) => {
          this.rows.set(response.content);
          this.total.set(response.totalElements);
          this.totalPages.set(response.totalPages);
          this.loading.set(false);
        },
        error: (error: unknown) => {
          this.loading.set(false);
          this.toast.error(errorMessage(error));
        }
      });
  }

  loadCurrent(): void {
    this.queueService.current().subscribe({
      next: (ticket) => this.current.set(ticket),
      error: (error: unknown) => this.toast.error(errorMessage(error))
    });
    this.dashboardService.stats().subscribe({
      next: (stats) => this.stats.set(stats),
      error: () => undefined
    });
  }

  refreshAll(): void {
    this.loadTickets();
    this.loadCurrent();
  }

  onSearchInput(value: string): void {
    this.searchChanges.next(value);
  }

  onStatusChange(value: string): void {
    this.status.set(value as TicketStatus | '');
    this.page.set(0);
    this.loadTickets();
  }

  onDateChange(value: string): void {
    this.date.set(value);
    this.page.set(0);
    this.loadTickets();
  }

  clearDate(): void {
    this.date.set('');
    this.page.set(0);
    this.loadTickets();
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.page()) {
      return;
    }
    this.page.set(page);
    this.loadTickets();
  }

  callNext(): void {
    if (this.calling()) {
      return;
    }
    this.calling.set(true);
    this.queueService.callNext().subscribe({
      next: (ticket) => {
        this.calling.set(false);
        this.toast.success(fill(this.t.toasts.calledNext, { number: ticket.queueNumber }));
        this.refreshAll();
      },
      error: (error: unknown) => {
        this.calling.set(false);
        this.toast.error(errorMessage(error));
      }
    });
  }

  start(ticket: QueueTicket): void {
    this.busyId.set(ticket.id);
    this.queueService.updateStatus(ticket.id, 'IN_PROGRESS').subscribe({
      next: () => {
        this.busyId.set(null);
        this.toast.success(fill(this.t.toasts.calledNext, { number: ticket.queueNumber }));
        this.refreshAll();
      },
      error: (error: unknown) => {
        this.busyId.set(null);
        this.toast.error(errorMessage(error));
      }
    });
  }

  async complete(ticket: QueueTicket): Promise<void> {
    const confirmed = await this.confirm.ask({
      title: this.t.queue.completeTitle,
      message: `#${ticket.queueNumber} - ${ticket.studentName}. ${this.t.queue.completeMessage}`,
      confirmLabel: this.t.queue.complete,
      cancelLabel: this.t.common.cancel
    });
    if (!confirmed) {
      return;
    }

    this.busyId.set(ticket.id);
    this.queueService.updateStatus(ticket.id, 'COMPLETED').subscribe({
      next: () => {
        this.busyId.set(null);
        this.toast.success(this.t.toasts.ticketCompleted);
        this.refreshAll();
      },
      error: (error: unknown) => {
        this.busyId.set(null);
        this.toast.error(errorMessage(error));
      }
    });
  }

  async cancel(ticket: QueueTicket): Promise<void> {
    const confirmed = await this.confirm.ask({
      title: this.t.queue.cancelTitle,
      message: `#${ticket.queueNumber} - ${ticket.studentName}. ${this.t.queue.cancelMessage}`,
      confirmLabel: this.t.queue.cancel,
      cancelLabel: this.t.common.cancel,
      danger: true
    });
    if (!confirmed) {
      return;
    }

    this.busyId.set(ticket.id);
    this.queueService.cancel(ticket.id).subscribe({
      next: () => {
        this.busyId.set(null);
        this.toast.success(this.t.toasts.ticketCancelled);
        this.refreshAll();
      },
      error: (error: unknown) => {
        this.busyId.set(null);
        this.toast.error(errorMessage(error));
      }
    });
  }

  openForm(): void {
    this.formOpen.set(true);
  }

  closeForm(): void {
    this.formOpen.set(false);
  }

  onRegistered(ticket: QueueTicket): void {
    this.formOpen.set(false);
    this.toast.success(fill(this.t.toasts.ticketCreated, { number: ticket.queueNumber }));
    this.page.set(0);
    this.refreshAll();
  }

  pad(value: number | null | undefined): string {
    return String(value ?? 0).padStart(3, '0');
  }

  private localToday(): string {
    const now = new Date();
    return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
  }
}
