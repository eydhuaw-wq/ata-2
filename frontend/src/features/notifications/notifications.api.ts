import { api, getData } from "@/lib/api/client";
import type { ApiResponse, NotificationItem } from "@/types/api";

export const notificationsApi = {
  list: () => getData<NotificationItem[]>("/notifications"),
  filtered: (month?: number, year?: number) =>
    getData<NotificationItem[]>("/notifications/filtered", {
      month: month || undefined,
      year: year || undefined,
    }),
  trash: (month?: number, year?: number) =>
    getData<NotificationItem[]>("/notifications/trash", {
      month: month || undefined,
      year: year || undefined,
    }),
  unreadCount: () => getData<number>("/notifications/unread-count"),
  markRead: async (id: number) => (await api.patch<ApiResponse<NotificationItem>>(`/notifications/${id}/read`)).data.data,
  markUnread: async (id: number) => (await api.patch<ApiResponse<NotificationItem>>(`/notifications/${id}/unread`)).data.data,
  moveToTrash: async (id: number) => (await api.patch<ApiResponse<NotificationItem>>(`/notifications/${id}/trash`)).data.data,
  restore: async (id: number) => (await api.patch<ApiResponse<NotificationItem>>(`/notifications/${id}/restore`)).data.data,
  permanentDelete: async (id: number) => (await api.delete<ApiResponse<void>>(`/notifications/${id}/permanent`)).data.data,
};