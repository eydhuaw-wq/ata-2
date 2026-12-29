import { api, getData } from "@/lib/api/client";
import type {
  ApiResponse,
  FileFormat,
  RequestStatus,
  WorkRequest,
  WorkRequestEvent,
  WorkRequestRevision,
  WorkRequestHistory,
  WorkStatusHistory,
  WorkListOption,
  WorkRequestStatistics,
} from "@/types/api";

export const workRequestsApi = {
  list: (params?: { status?: RequestStatus; search?: string; month?: number; year?: number; assigneeId?: number; projectName?: string }) =>
    getData<WorkRequest[]>("/work-requests", params),
  get: (id: number) => getData<WorkRequest>(`/work-requests/${id}`),
  create: async (body: { title: string; description: string; deadline: string | null; deadlineDatetime?: string | null; requestCode?: string | null; department: string | null; deliveryFormat: FileFormat | null; note: string | null; inputDate?: string; projectManagementNumber?: string | null; businessDivisionName?: string | null; departmentContactPerson?: string | null; projectName?: string; workContent?: string; fileType?: FileFormat | null; desiredDeliveryDate?: string | null; remarks?: string | null; quantity?: number | null; estimatedHours?: number | null }) =>
    (await api.post<ApiResponse<WorkRequest>>("/work-requests", body)).data.data,
  update: async (id: number, body: { title?: string; description?: string; deadline?: string | null; deadlineDatetime?: string | null; requestCode?: string; department?: string | null; deliveryFormat?: FileFormat | null; note?: string | null; inputDate?: string; projectManagementNumber?: string | null; businessDivisionName?: string | null; departmentContactPerson?: string | null; projectName?: string; workContent?: string; fileType?: FileFormat | null; desiredDeliveryDate?: string | null; remarks?: string | null; quantity?: number | null; comment?: string }) =>
    (await api.patch<ApiResponse<WorkRequest>>(`/work-requests/${id}`, body)).data.data,
  updateStatus: async (id: number, status: RequestStatus, comment?: string) =>
    (await api.patch<ApiResponse<WorkRequest>>(`/work-requests/${id}/status`, { status, comment })).data.data,
  updateProcessing: async (id: number, body: {
    assigneeName?: string | null;
    jp?: string | null;
    op?: string | null;
    estimatedHours?: number | null;
    confirmedHours?: number | null;
    jpHours?: number | null;
    opHours?: number | null;
    processingContent?: string | null;
    agreedDeadline?: string | null;
    companyInputDate?: string | null;
    status: RequestStatus;
    comment?: string;
  }) => (await api.patch<ApiResponse<WorkRequest>>(`/work-requests/${id}/processing`, body)).data.data,
  comment: (id: number, comment: string) => api.post(`/work-requests/${id}/comments`, { comment }),
  revisions: (id: number) => getData<WorkRequestRevision[]>(`/work-requests/${id}/revisions`),
  statusHistory: (id: number) => getData<WorkStatusHistory[]>(`/work-requests/${id}/status-history`),
  events: (id: number) => getData<WorkRequestEvent[]>(`/work-requests/${id}/events`),
  history: (id: number) => getData<WorkRequestHistory[]>(`/work-requests/${id}/history`),
  statistics: (year: number, month?: number) =>
    getData<WorkRequestStatistics>(`/work-requests/statistics?year=${year}${month ? `&month=${month}` : ""}`),
  updateMonthlyQuantity: async (year: number, month: number, quantity: number) =>
    (await api.patch<ApiResponse<number>>("/work-requests/statistics/quantity", { year, month, quantity })).data.data,
  assignStaff: (requestId: number, staffId: number) => api.post(`/work-requests/${requestId}/staff/${staffId}`),
  removeStaff: (requestId: number, staffId: number) => api.delete(`/work-requests/${requestId}/staff/${staffId}`),
};

export const workListOptionsApi = {
  list: (type: "OP" | "JP", activeOnly = true) =>
    getData<WorkListOption[]>(`/work-list-options?type=${type}&activeOnly=${activeOnly}`),
  create: async (type: "OP" | "JP", body: { code: string; name?: string; active?: boolean }) =>
    (await api.post<ApiResponse<WorkListOption>>(`/work-list-options?type=${type}`, body)).data.data,
  update: async (optionId: number, body: { code: string; name?: string; active?: boolean }) =>
    (await api.patch<ApiResponse<WorkListOption>>(`/work-list-options/${optionId}`, body)).data.data,
};