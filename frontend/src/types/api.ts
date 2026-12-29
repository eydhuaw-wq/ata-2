export type Role = "CUSTOMER" | "ADMIN" | "STAFF";
export type RequestStatus =
  | "ATA_INPUT"
  | "ATA_CORRECTING"
  | "ATA_INTERNAL_1"
  | "ATA_INTERNAL_2"
  | "ATA_INTERNAL_3"
  | "ATA_INTERNAL_4"
  | "ATA_COMPLETED"
  | "DTP_RECEIVED_PENDING"
  | "DTP_IN_PROGRESS"
  | "DTP_DELIVERED";
export type FileFormat = "PDF" | "MP4" | "DOCX" | "XLSX" | "PPTX" | "AI" | "PSD" | "JPG" | "PNG" | "OTHER";
export type NotificationType =
  | "NEW_REQUEST"
  | "STATUS_CHANGED"
  | "NEW_REVISION"
  | "DELIVERABLE_RECORDED"
  | "HOURS_CONFIRMED"
  | "HOURS_ADJUSTED"
  | "COMMENTED";
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface ApiErrorResponse {
  success?: false;
  message?: string;
  data?: null;
  errors?: Record<string, string>;
  timestamp?: string;
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  username: string;
}

export interface User {
  id: number;
  organizationId: number | null;
  fullName: string;
  email: string;
  username: string;
  accountStatus: "ACTIVE" | "INACTIVE" | "LOCKED";
  roles: string[];
  staffCategoryCodes: string[];
  createdAt: string;
  updatedAt: string;
}

export interface WorkRequest {
  id: number;
  organizationId: number;
  requestedById: number;
  title: string;
  description: string;
  requestCode: string | null;
  enteredAt: string | null;
  department: string | null;
  deliveryFormat: FileFormat | null;
  assigneeName: string | null;
  jp: string | null;
  op: string | null;
  processingContent: string | null;
  note: string | null;
  status: RequestStatus;
  deadline: string | null;
  originalDeadline: string | null;
  revisionCount: number;
  estimatedHours: number | null;
  confirmedHours: number | null;
  createdAt: string;
  updatedAt: string;
  st1: string | null;
  inputDate: string | null;
  projectManagementNumber: string | null;
  businessDivisionName: string | null;
  departmentContactPerson: string | null;
  projectName: string | null;
  workContent: string | null;
  fileType: string | null;
  desiredDeliveryDate: string | null;
  desiredDeliveryDatetime: string | null;
  remarks: string | null;
  progressStatus: string | null;
  companyInputDate: string | null;
  jpHours: number | null;
  opHours: number | null;
  actualWorkHours: number | null;
  createdById: number | null;
  updatedById: number | null;
  createdByName: string | null;
  updatedByName: string | null;
  quantity: number;
  requestedByUsername: string | null;
}

export interface Organization {
  id: number;
  name: string;
  organizationType: "CUSTOMER" | "PROVIDER";
  departmentContact: string | null;
  email: string | null;
  phone: string | null;
  address: string | null;
  companyCode: string | null;
  active: boolean;
  deletedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface MonthlyWorkRequestStatistics {
  month: number;
  quantity: number;
  actualTime: number;
  standardTime: number;
  difference: number;
}

export interface WorkRequestStatistics {
  year: number;
  month: number | null;
  allYear: boolean;
  quantity: number;
  actualTime: number;
  standardTime: number;
  difference: number;
  months: MonthlyWorkRequestStatistics[];
}

export interface WorkRequestHistory {
  id: number;
  workRequestId: number;
  actorUserId: number;
  actorName: string | null;
  actorRole: "CUSTOMER" | "STAFF";
  actionType: "CREATE" | "UPDATE" | "STATUS_UPDATE" | "PROCESS_UPDATE";
  inputDate: string | null;
  desiredDeliveryDate: string | null;
  progressStatus: RequestStatus | null;
  estimatedHours: number | null;
  actualWorkHours: number | null;
  jpHours: number | null;
  opHours: number | null;
  assigneeName: string | null;
  changedFields: Record<string, unknown> | null;
  createdAt: string;
}

export interface WorkRequestRevision {
  id: number;
  revisedBy: number;
  revisionNumber: number;
  changedFields: Record<string, unknown>;
  comment: string | null;
  createdAt: string;
}

export interface WorkStatusHistory {
  id: number;
  changedBy: number;
  changedByName: string | null;
  changedByRole: string | null;
  oldStatus: RequestStatus | null;
  newStatus: RequestStatus;
  comment: string | null;
  createdAt: string;
}

export interface WorkRequestEvent {
  id: number;
  actorId: number | null;
  actorName: string | null;
  actorRole: string | null;
  eventType: string;
  payload: Record<string, unknown>;
  createdAt: string;
}

export interface NotificationItem {
  id: number;
  workRequestId: number | null;
  workRequestCode: string | null;
  workRequestTitle: string | null;
  notificationType: NotificationType;
  title: string;
  message: string;
  senderRole: "CUSTOMER" | "STAFF" | null;
  read: boolean;
  deleted: boolean;
  createdAt: string;
  readAt: string | null;
  deletedAt: string | null;
}

export interface WorkListOption {
  id: number;
  optionType: "OP" | "JP";
  code: string;
  name: string | null;
  active: boolean;
}