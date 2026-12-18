import { Component, OnInit, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';
import { errorMessage } from '../../core/api-error';
import { QueueTicket, StudentOption } from '../../core/models';
import { QueueService } from '../../core/queue.service';
import { StudentService } from '../../core/student.service';
import { STRINGS } from '../../core/strings';

@Component({
  selector: 'app-queue-form',
  imports: [FormsModule],
  templateUrl: './queue-form.component.html',
  styleUrl: './queue-form.component.scss'
})
export class QueueFormComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly queueService = inject(QueueService);
  private readonly searchChanges = new Subject<string>();

  readonly registered = output<QueueTicket>();
  readonly closed = output<void>();

  readonly t = STRINGS;
  readonly results = signal<StudentOption[]>([]);
  readonly selected = signal<StudentOption | null>(null);
  readonly searching = signal(false);
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);
  readonly notes = signal('');
  readonly query = signal('');

  ngOnInit(): void {
    this.searchChanges.pipe(debounceTime(250), distinctUntilChanged()).subscribe((value) => {
      this.search(value);
    });
    this.search('');
  }

  onSearchInput(value: string): void {
    this.query.set(value);
    this.searchChanges.next(value);
  }

  select(option: StudentOption): void {
    this.selected.set(option);
  }

  changeSelection(): void {
    this.selected.set(null);
  }

  submit(): void {
    const student = this.selected();
    if (!student || this.submitting()) {
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    this.queueService.register(student.id, this.notes()).subscribe({
      next: (ticket) => {
        this.submitting.set(false);
        this.registered.emit(ticket);
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(errorMessage(error));
      }
    });
  }

  close(): void {
    if (!this.submitting()) {
      this.closed.emit();
    }
  }

  private search(query: string): void {
    this.searching.set(true);
    this.studentService.options(query).subscribe({
      next: (list) => {
        this.results.set(list);
        this.searching.set(false);
      },
      error: (error: unknown) => {
        this.searching.set(false);
        this.error.set(errorMessage(error));
      }
    });
  }
}
