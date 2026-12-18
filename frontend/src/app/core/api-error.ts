import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from './models';
import { STRINGS } from './strings';

/** Turns any HTTP failure into one readable sentence for a toast. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return STRINGS.common.networkError;
    }
    const body = error.error as ApiError | string | null;
    if (body && typeof body === 'object') {
      if (body.fieldErrors) {
        const first = Object.values(body.fieldErrors)[0];
        if (first) {
          return first;
        }
      }
      if (body.message) {
        return body.message;
      }
    }
    if (typeof body === 'string' && body.trim()) {
      return body;
    }
    return error.message || STRINGS.common.errorTitle;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return STRINGS.common.errorTitle;
}

/** Field errors from a 400 response, keyed by form control name. */
export function fieldErrors(error: unknown): Record<string, string> {
  if (error instanceof HttpErrorResponse && error.error && typeof error.error === 'object') {
    return (error.error as ApiError).fieldErrors ?? {};
  }
  return {};
}
