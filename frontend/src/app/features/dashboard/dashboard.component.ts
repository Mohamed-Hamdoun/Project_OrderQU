import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { errorMessage } from '../../core/api-error';
import { DashboardService } from '../../core/dashboard.service';
import { DashboardStats, QueueTicket } from '../../core/models';
import { QueueService } from '../../core/queue.service';
import { STRINGS, fill } from '../../core/strings';
import { ToastService } from '../../core/toast.service';
import { StatusBadgeComponent } from '../../shared/status-badge.component';

interface StatCard {
  label: string;
  value: number;
  tone: 'neutral' | 'waiting' | 'progress' | 'completed' | 'cancelled';
}

@Component({
  selector: 'app-dashboard',
  imports: [DatePipe, RouterLink, StatusBadgeComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  private readonly queueService = inject(QueueService);
  private readonly toast = inject(ToastService);

  readonly t = STRINGS;
  readonly today = new Date();

  readonly stats = signal<DashboardStats | null>(null);
  readonly current = signal<QueueTicket | null>(null);
  readonly loading = signal(true);
  readonly calling = signal(false);

  readonly statCards = computed<StatCard[]>(() => {
    const stats = this.stats();
    return [
      { label: this.t.dashboard.stats.totalStudents, value: stats?.totalStudents ?? 0, tone: 'neutral' },
      { label: this.t.dashboard.stats.waiting, value: stats?.waiting ?? 0, tone: 'waiting' },
      { label: this.t.dashboard.stats.inProgress, value: stats?.inProgress ?? 0, tone: 'progress' },
      { label: this.t.dashboard.stats.completed, value: stats?.completed ?? 0, tone: 'completed' },
      { label: this.t.dashboard.stats.cancelled, value: stats?.cancelled ?? 0, tone: 'cancelled' }
    ];
  });

  readonly visibleDepartments = computed(() => (this.stats()?.studentsByDepartment ?? []).slice(0, 6));

  readonly hiddenDepartments = computed(() =>
    Math.max(0, (this.stats()?.studentsByDepartment ?? []).length - 6)
  );

  readonly maxDepartment = computed(() => {
    const rows = this.stats()?.studentsByDepartment ?? [];
    return Math.max(1, ...rows.map((row) => row.total));
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    forkJoin({
      stats: this.dashboardService.stats(),
      current: this.queueService.current()
    }).subscribe({
      next: ({ stats, current }) => {
        this.stats.set(stats);
        this.current.set(current);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.toast.error(errorMessage(error));
      }
    });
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
        this.load();
      },
      error: (error: unknown) => {
        this.calling.set(false);
        this.toast.error(errorMessage(error));
      }
    });
  }

  pad(value: number | null | undefined): string {
    return String(value ?? 0).padStart(3, '0');
  }

  barWidth(total: number): number {
    return Math.round((total / this.maxDepartment()) * 100);
  }
}
