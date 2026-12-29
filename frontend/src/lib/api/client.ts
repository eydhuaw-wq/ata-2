import axios from "axios";
import type { ApiErrorResponse, ApiResponse } from "@/types/api";
import { useAuthStore } from "@/stores/auth-store";

const baseURL = process.env.NEXT_PUBLIC_API_URL
  ?? (process.env.NODE_ENV === "development" ? "http://localhost:8080/api/v1" : undefined);

export const api = axios.create({
  baseURL,
  headers: { "Content-Type": "application/json", Accept: "application/json" },
  timeout: 20_000,
});

api.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (axios.isAxiosError<ApiErrorResponse>(error)) {
      if (error.response?.status === 401 && typeof window !== "undefined") {
        useAuthStore.getState().clearSession();
      }
      return Promise.reject(error);
    }
    return Promise.reject(error);
  },
);

export async function getData<T>(path: string, params?: object) {
  const response = await api.get<ApiResponse<T>>(path, { params });
  return response.data.data;
}

export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiErrorResponse>(error)) {
    if (error.response?.data?.errors) return Object.values(error.response.data.errors).map(toJapaneseMessage).join(" ");
    if (error.response?.data?.message) return toJapaneseMessage(error.response.data.message);
    if (error.response?.status === 403) return "この操作を実行する権限がありません。";
    if (error.code === "ERR_NETWORK") return "APIに接続できません。バックエンドおよびNEXT_PUBLIC_API_URLを確認してください。";
  }
  return "エラーが発生しました。もう一度お試しください。";
}

export function toJapaneseMessage(message: string): string {
  const statusLabels: Record<string, string> = {
    ATA_INPUT: "受付済み",
    ATA_CORRECTING: "差し戻し",
    ATA_INTERNAL_1: "内校１",
    ATA_INTERNAL_2: "内校２",
    ATA_INTERNAL_3: "内校３",
    ATA_INTERNAL_4: "内校４",
    ATA_COMPLETED: "完了",
    DTP_RECEIVED_PENDING: "受注済み",
    DTP_IN_PROGRESS: "対応中",
    DTP_DELIVERED: "納品済み",
  };
  const normalized = Object.entries(statusLabels).reduce(
    (text, [status, label]) =>
      text.replace(new RegExp(`\\b${status}\\b`, "g"), label),
    message.trim(),
  );
  const mappings: Array<[RegExp, string]> = [
    [/^Validation failed$/i, "入力内容を確認してください。"],
    [/^Access denied$/i, "アクセスが拒否されました。"],
    [/^Authentication required$/i, "認証が必要です。"],
    [/^Invalid username or password$/i, "ユーザー名またはパスワードが正しくありません。"],
    [/^User not found$/i, "該当するユーザーが見つかりません。"],
    [/^Work request not found$/i, "該当する作業依頼が見つかりません。"],
    [/^Notification not found$/i, "該当する通知が見つかりません。"],
    [/^Administrator access is required$/i, "管理者権限が必要です。"],
    [/^The request conflicts with existing data$/i, "既存のデータと競合しています。"],
    [/^An unexpected error occurred$/i, "エラーが発生しました。"],
    [/^Something went wrong\. Please try again\.$/i, "エラーが発生しました。もう一度お試しください。"],
    [/Yêu cầu công việc mới/i, "新しい作業依頼"],
    [/Yêu cầu đã được công ty cập nhật/i, "作業依頼が会社により更新されました"],
    [/Công ty đã cập nhật thông tin xử lý cho yêu cầu/i, "会社が依頼の処理情報を更新しました"],
    [/Đã bắt đầu sản xuất/i, "制作を開始しました"],
    [/Đội DTP\+ đã bắt đầu xử lý yêu cầu của bạn/i, "DTP+チームが依頼の処理を開始しました。"],
    [/Work request status changed/i, "作業依頼のステータスが変更されました"],
    [/Work request assigned/i, "作業依頼が割り当てられました"],
    [/Work request assignment removed/i, "作業依頼の割り当てが解除されました"],
    [/Deliverable recorded/i, "成果物が登録されました"],
    [/Work hours confirmed/i, "作業時間が確定しました"],
    [/Work hours adjusted/i, "作業時間が調整されました"],
  ];
  return mappings.find(([pattern]) => pattern.test(normalized))?.[1] ?? normalized;
}