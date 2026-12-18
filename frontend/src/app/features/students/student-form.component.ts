import { Component, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { errorMessage, fieldErrors } from '../../core/api-error';
import { Student, StudentRequest } from '../../core/models';
import { StudentService } from '../../core/student.service';
import { STRINGS } from '../../core/strings';

@Component({
  selector: 'app-student-form',
  imports: [ReactiveFormsModule],
  templateUrl: './student-form.component.html',
  styleUrl: './student-form.component.scss'
})
export class StudentFormComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly studentService = inject(StudentService);

  readonly student = input<Student | null>(null);
  readonly saved = output<void>();
  readonly closed = output<void>();

  readonly t = STRINGS;
  readonly departments = STRINGS.departments;
  readonly years = [1, 2, 3, 4, 5, 6];
  readonly saving = signal(false);
  readonly serverErrors = signal<Record<string, string>>({});
  readonly formError = signal<string | null>(null);

  readonly form = this.formBuilder.nonNullable.group({
    universityId: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9-]{4,20}$/)]],
    fullName: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(120)]],
    phone: ['', [Validators.required, Validators.pattern(/^\+?[0-9\s-]{8,20}$/)]],
    email: ['', [Validators.required, Validators.email]],
    department: ['', [Validators.required]],
    academicYear: [1, [Validators.required, Validators.min(1), Validators.max(6)]]
  });

  constructor() {
    effect(() => {
      const student = this.student();
      if (student) {
        this.form.patchValue({
          universityId: student.universityId,
          fullName: student.fullName,
          phone: student.phone,
          email: student.email,
          department: student.department,
          academicYear: student.academicYear
        });
      } else {
        this.form.reset({ academicYear: 1 });
      }
    });
  }

  get isEditing(): boolean {
    return this.student() !== null;
  }

  messageFor(field: string): string | null {
    const control = this.form.get(field);
    const serverError = this.serverErrors()[field];
    if (!control || !control.touched || control.valid) {
      return serverError ?? null;
    }
    if (control.hasError('required')) {
      return this.t.validation.required;
    }
    if (control.hasError('email')) {
      return this.t.validation.email;
    }
    if (control.hasError('pattern')) {
      return field === 'phone' ? this.t.validation.phone : this.t.validation.universityId;
    }
    if (control.hasError('minlength')) {
      return this.t.validation.tooShort;
    }
    if (control.hasError('min') || control.hasError('max')) {
      return this.t.validation.academicYear;
    }
    return serverError ?? null;
  }

  submit(): void {
    if (this.saving()) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const request: StudentRequest = {
      universityId: value.universityId.trim(),
      fullName: value.fullName.trim(),
      phone: value.phone.trim(),
      email: value.email.trim(),
      department: value.department,
      academicYear: Number(value.academicYear)
    };

    this.saving.set(true);
    this.serverErrors.set({});
    this.formError.set(null);

    const current = this.student();
    const request$ = current
      ? this.studentService.update(current.id, request)
      : this.studentService.create(request);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.saved.emit();
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(error));
        this.formError.set(errorMessage(error));
      }
    });
  }

  close(): void {
    if (!this.saving()) {
      this.closed.emit();
    }
  }
}
