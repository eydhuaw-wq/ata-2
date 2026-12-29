import { create } from "zustand";
import type { LoginResponse, Role } from "@/types/api";

const TOKEN_KEY = "ata.access-token";
const USERNAME_KEY = "ata.username";

interface AuthState {
  token: string | null;
  username: string | null;
  roles: Role[];
  hydrated: boolean;
  saveSession: (response: LoginResponse, username: string) => void;
  restoreSession: () => void;
  clearSession: () => void;
}

function readClaims(token: string): { username: string | null; roles: Role[] } {
  try {
    const encoded = token.split(".")[1];
    if (!encoded) return { username: null, roles: [] };
    const payload = JSON.parse(atob(encoded.replace(/-/g, "+").replace(/_/g, "/"))) as {
      sub?: string;
      roles?: string[];
    };
    const allowed = new Set<Role>(["CUSTOMER", "ADMIN", "STAFF"]);
    const subject = payload.sub ?? null;
    return {
      username: subject?.includes("@") ? subject.slice(0, subject.indexOf("@")) : subject,
      roles: (payload.roles ?? []).filter((role): role is Role => allowed.has(role as Role)),
    };
  } catch {
    return { username: null, roles: [] };
  }
}

export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  username: null,
  roles: [],
  hydrated: false,
  saveSession: (response, username) => {
    const resolvedUsername = response.username
      ?? (username.includes("@") ? username.slice(0, username.indexOf("@")) : username);
    if (typeof window !== "undefined") {
      window.sessionStorage.setItem(TOKEN_KEY, response.accessToken);
      window.sessionStorage.setItem(USERNAME_KEY, resolvedUsername);
    }
    set({ token: response.accessToken, username: resolvedUsername, roles: readClaims(response.accessToken).roles, hydrated: true });
    if (typeof window !== "undefined") window.dispatchEvent(new Event("auth:changed"));
  },
  restoreSession: () => {
    if (typeof window === "undefined") return;
    const token = window.sessionStorage.getItem(TOKEN_KEY);
    const claims = token ? readClaims(token) : { username: null, roles: [] };
    const storedUsername = window.sessionStorage.getItem(USERNAME_KEY);
    const username = storedUsername?.includes("@")
      ? storedUsername.slice(0, storedUsername.indexOf("@"))
      : storedUsername ?? claims.username;
    set({ token, username, roles: claims.roles, hydrated: true });
  },
  clearSession: () => {
    if (typeof window !== "undefined") {
      window.sessionStorage.removeItem(TOKEN_KEY);
      window.sessionStorage.removeItem(USERNAME_KEY);
    }
    set({ token: null, username: null, roles: [], hydrated: true });
    if (typeof window !== "undefined") window.dispatchEvent(new Event("auth:changed"));
  },
}));