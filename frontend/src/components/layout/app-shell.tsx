"use client";

import { useState } from "react";
import { AuthGate } from "@/components/auth/auth-gate";
import { AppSidebar } from "@/components/layout/app-sidebar";
import { AppHeader } from "@/components/layout/app-header";

export function AppShell({ children }: Readonly<{ children: React.ReactNode }>) {
  const [mobileOpen, setMobileOpen] = useState(false);
  return (
    <AuthGate>
      <div className="min-h-screen">
        <AppSidebar mobileOpen={mobileOpen} onClose={() => setMobileOpen(false)} />
        <div className="min-h-screen lg:pl-[256px]">
          <AppHeader onMenuClick={() => setMobileOpen(true)} />
          <main className="page-content mx-auto max-w-[1600px] px-8 py-7">{children}</main>
        </div>
      </div>
    </AuthGate>
  );
}