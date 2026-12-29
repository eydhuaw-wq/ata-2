"use client";

import { AuthGate } from "@/components/auth/auth-gate";

export default function AdminLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <AuthGate roles={["ADMIN"]}>{children}</AuthGate>;
}
