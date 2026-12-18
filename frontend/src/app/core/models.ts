export interface AdminProfile {
  id: number;
  username: string;
  fullName: string;
  role: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresInSeconds: number;
  admin: AdminProfile;
}

export type TicketStatus = 'WAITING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface Student {
  id: number;
  universityId: string;
  fullName: string;
  phone: string;
  email: string;
  department: string;
  academicYear: number;
  createdAt: string;
  updatedAt: string;
}

export interface StudentRequest {
  universityId: string;
  fullName: string;
  phone: string;
  email: string;
  department: string;
  academicYear: number;
}

export interface StudentOption {
  id: number;
  universityId: string;
  fullName: string;
  department: string;
}

export interface QueueTicket {
  id: number;
  queueNumber: number;
  queueDate: string;
  status: TicketStatus;
  studentId: number;
  universityId: string;
  studentName: string;
  department: string;
  phone: string;
  createdAt: string;
  calledAt?: string;
  closedAt?: string;
  servedBy?: string;
  notes?: string;
  waitingAhead?: number;
}

export interface DepartmentStat {
  department: string;
  total: number;
}

export interface DashboardStats {
  totalStudents: number;
  waiting: number;
  inProgress: number;
  completed: number;
  cancelled: number;
  currentQueueNumber: number | null;
  ticketsToday: number;
  completedToday: number;
  averageServiceMinutes: number;
  studentsByDepartment: DepartmentStat[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}
