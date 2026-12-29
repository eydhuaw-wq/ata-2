import { api } from "@/lib/api/client";
import type { ApiResponse, LoginResponse } from "@/types/api";

export async function login(username: string, password: string) {
  const response = await api.post<ApiResponse<LoginResponse>>("/auth/login", { username, password });
  return response.data.data;
}

export async function changePassword(currentPassword: string, newPassword: string) {
  const response = await api.post<ApiResponse<void>>("/auth/change-password", {
    currentPassword,
    newPassword,
  });
  return response.data;
}