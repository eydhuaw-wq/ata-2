import { create } from "zustand";
import type { LoginResponse, Role } from "@/types/api";

const TOKEN_KEY = "ata.access-token";

interface AuthState {
  token: string | null;
  email: string | null;
  roles: Role[];
  hydrated: boolean;
  saveSession: (response: LoginResponse, email: string) => void;
  restoreSession: () => void;
  clearSession: () => void;
}

function readClaims(token: string): { email: string | null; roles: Role[] } {
  try {
    const encoded = token.split(".")[1];
    if (!encoded) return { email: null, roles: [] };
    const payload = JSON.parse(atob(encoded.replace(/-/g, "+").replace(/_/g, "/"))) as {
      sub?: string;
      roles?: string[];
    };
    const allowed = new Set<Role>(["COMPANY", "CUSTOMER", "ADMIN", "STAFF"]);
    return {
      email: payload.sub ?? null,
      roles: (payload.roles ?? []).filter((role): role is Role => allowed.has(role as Role)),
    };
  } catch {
    return { email: null, roles: [] };
  }
}

export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  email: null,
  roles: [],
  hydrated: false,
  saveSession: (response, email) => {
    if (typeof window !== "undefined") window.sessionStorage.setItem(TOKEN_KEY, response.accessToken);
    set({ token: response.accessToken, email, roles: readClaims(response.accessToken).roles, hydrated: true });
    if (typeof window !== "undefined") window.dispatchEvent(new Event("auth:changed"));
  },
  restoreSession: () => {
    if (typeof window === "undefined") return;
    const token = window.sessionStorage.getItem(TOKEN_KEY);
    const claims = token ? readClaims(token) : { email: null, roles: [] };
    set({ token, email: claims.email, roles: claims.roles, hydrated: true });
  },
  clearSession: () => {
    if (typeof window !== "undefined") window.sessionStorage.removeItem(TOKEN_KEY);
    set({ token: null, email: null, roles: [], hydrated: true });
    if (typeof window !== "undefined") window.dispatchEvent(new Event("auth:changed"));
  },
}));