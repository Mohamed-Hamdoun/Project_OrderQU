import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';
import { errorMessage } from '../../core/api-error';
import { ConfirmService } from '../../core/confirm.service';
import { Student } from '../../core/models';
import { StudentService } from '../../core/student.service';
import { STRINGS, fill } from '../../core/strings';
import { ToastService } from '../../core/toast.service';
import { StudentFormComponent } from './student-form.component';

@Component({
  selector: 'app-students',
  imports: [StudentFormComponent],
  templateUrl: './students.component.html',
  styleUrl: './students.component.scss'
})
export class StudentsComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly searchChanges = new Subject<string>();

  readonly t = STRINGS;
  readonly pageSize = 10;

  readonly rows = signal<Student[]>([]);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly page = signal(0);
  readonly search = signal('');
  readonly loading = signal(true);
  readonly formOpen = signal(false);
  readonly editing = signal<Student | null>(null);
  readonly busyId = signal<number | null>(null);

  readonly showingFrom = computed(() => (this.total() === 0 ? 0 : this.page() * this.pageSize + 1));
  readonly showingTo = computed(() => Math.min(this.total(), (this.page() + 1) * this.pageSize));
  readonly rangeLabel = computed(() =>
    fill(this.t.common.showing, {
      from: this.showingFrom(),
      to: this.showingTo(),
      total: this.total()
    })
  );

  ngOnInit(): void {
    this.searchChanges.pipe(debounceTime(300), distinctUntilChanged()).subscribe((value) => {
      this.search.set(value);
      this.page.set(0);
      this.load();
    });
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.studentService
      .list({ search: this.search(), page: this.page(), size: this.pageSize })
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

  onSearchInput(value: string): void {
    this.searchChanges.next(value);
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.page()) {
      return;
    }
    this.page.set(page);
    this.load();
  }

  openCreate(): void {
    this.editing.set(null);
    this.formOpen.set(true);
  }

  openEdit(student: Student): void {
    this.editing.set(student);
    this.formOpen.set(true);
  }

  closeForm(): void {
    this.formOpen.set(false);
  }

  onSaved(): void {
    const wasEditing = this.editing() !== null;
    this.formOpen.set(false);
    this.toast.success(wasEditing ? this.t.toasts.studentUpdated : this.t.toasts.studentCreated);
    this.load();
  }

  async remove(student: Student): Promise<void> {
    const confirmed = await this.confirm.ask({
      title: this.t.students.deleteTitle,
      message: `${student.fullName} (${student.universityId}). ${this.t.students.deleteMessage}`,
      confirmLabel: this.t.students.delete,
      cancelLabel: this.t.common.cancel,
      danger: true
    });

    if (!confirmed) {
      return;
    }

    this.busyId.set(student.id);
    this.studentService.remove(student.id).subscribe({
      next: () => {
        this.busyId.set(null);
        this.toast.success(this.t.toasts.studentDeleted);
        if (this.rows().length === 1 && this.page() > 0) {
          this.page.update((page) => page - 1);
        }
        this.load();
      },
      error: (error: unknown) => {
        this.busyId.set(null);
        this.toast.error(errorMessage(error));
      }
    });
  }

  initials(name: string): string {
    return name
      .split(' ')
      .filter((part) => part.length > 0)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase() ?? '')
      .join('');
  }
}
