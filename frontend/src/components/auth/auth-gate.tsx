"use client";

import { useEffect } from "react";
import { usePathname, useRouter } from "next/navigation";
import { LoaderCircle } from "lucide-react";
import type { Role } from "@/types/api";
import { useAuthStore } from "@/stores/auth-store";

export function AuthGate({ children, roles }: Readonly<{ children: React.ReactNode; roles?: Role[] }>) {
  const router = useRouter();
  const pathname = usePathname();
  const { token, roles: userRoles, hydrated } = useAuthStore();
  const allowed = !roles || roles.some((role) => userRoles.includes(role));

  useEffect(() => {
    if (hydrated && !token) router.replace(`/login?next=${encodeURIComponent(pathname)}`);
    else if (hydrated && token && !allowed) router.replace("/unauthorized");
  }, [allowed, hydrated, pathname, router, token]);

  if (!hydrated || !token || !allowed) {
    return <div className="grid min-h-screen place-items-center text-muted"><LoaderCircle className="animate-spin" /></div>;
  }
  return children;
}