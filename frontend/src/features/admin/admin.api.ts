import { api, getData } from "@/lib/api/client";
import type { ApiResponse, Organization, User } from "@/types/api";

export const adminApi = {
  users: () => getData<User[]>("/users"),
  organizations: () => getData<Organization[]>("/organizations"),
  workRequests: () => getData<unknown[]>("/work-requests"),
  createOrganization: async (body: {
    name: string;
    companyCode?: string;
    organizationType: "CUSTOMER" | "PROVIDER";
    departmentContact?: string;
    email?: string;
    phone?: string;
    address?: string;
  }) => (await api.post<ApiResponse<Organization>>("/organizations", body)).data.data,
  setOrganizationActive: async (id: number, active: boolean) =>
    (await api.patch<ApiResponse<Organization>>(`/organizations/${id}/active?active=${active}`)).data.data,
  deleteOrganization: async (id: number) => api.delete(`/organizations/${id}`),
  createUser: async (body: {
    fullName: string;
    email: string;
    username?: string;
    password: string;
    organizationId?: number;
    roles: string[];
    staffCategoryCodes?: string[];
  }) => (await api.post<ApiResponse<User>>("/users", body)).data.data,
  updateUser: async (id: number, body: {
    fullName?: string;
    email?: string;
    username?: string;
    accountStatus?: "ACTIVE" | "INACTIVE" | "LOCKED";
    organizationId?: number;
    roles?: string[];
    staffCategoryCodes?: string[];
    newPassword?: string;
  }) => (await api.patch<ApiResponse<User>>(`/users/${id}`, body)).data.data,
  deleteUser: async (id: number) => api.delete(`/users/${id}`),
};
