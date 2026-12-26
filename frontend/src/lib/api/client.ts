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
    if (error.response?.data?.errors) return Object.values(error.response.data.errors).join(" ");
    if (error.response?.data?.message) return error.response.data.message;
    if (error.response?.status === 403) return "You do not have permission to perform this action.";
    if (error.code === "ERR_NETWORK") return "Could not reach the API. Check the backend and NEXT_PUBLIC_API_URL.";
  }
  return "Something went wrong. Please try again.";
}