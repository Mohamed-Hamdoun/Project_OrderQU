import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PageResponse, QueueTicket, TicketStatus } from './models';

export interface QueueQuery {
  status?: TicketStatus | '';
  date?: string;
  search?: string;
  page?: number;
  size?: number;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class QueueService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/queue`;

  list(query: QueueQuery): Observable<PageResponse<QueueTicket>> {
    let params = new HttpParams()
      .set('page', String(query.page ?? 0))
      .set('size', String(query.size ?? 10))
      .set('sort', query.sort ?? 'queueNumber,asc');

    if (query.status) {
      params = params.set('status', query.status);
    }
    if (query.date) {
      params = params.set('date', query.date);
    }
    if (query.search?.trim()) {
      params = params.set('search', query.search.trim());
    }

    return this.http.get<PageResponse<QueueTicket>>(`${this.baseUrl}/tickets`, { params });
  }

  current(): Observable<QueueTicket | null> {
    return this.http.get<QueueTicket | null>(`${this.baseUrl}/current`);
  }

  register(studentId: number, notes?: string): Observable<QueueTicket> {
    return this.http.post<QueueTicket>(`${this.baseUrl}/tickets`, {
      studentId,
      notes: notes?.trim() || null
    });
  }

  callNext(): Observable<QueueTicket> {
    return this.http.post<QueueTicket>(`${this.baseUrl}/call-next`, {});
  }

  updateStatus(id: number, status: TicketStatus, notes?: string): Observable<QueueTicket> {
    return this.http.patch<QueueTicket>(`${this.baseUrl}/tickets/${id}/status`, {
      status,
      notes: notes ?? null
    });
  }

  cancel(id: number, reason?: string): Observable<QueueTicket> {
    return this.http.post<QueueTicket>(`${this.baseUrl}/tickets/${id}/cancel`, {
      status: 'CANCELLED',
      notes: reason ?? null
    });
  }
}
