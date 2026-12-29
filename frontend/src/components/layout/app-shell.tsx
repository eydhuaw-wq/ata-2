"use client";

import { useState } from "react";
import { AuthGate } from "@/components/auth/auth-gate";
import { AppSidebar } from "@/components/layout/app-sidebar";
import { AppHeader } from "@/components/layout/app-header";

export function AppShell({ children }: Readonly<{ children: React.ReactNode }>) {
  const [mobileOpen, setMobileOpen] = useState(false);
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  return (
    <AuthGate>
      <div className="min-h-screen">
        <AppSidebar
          mobileOpen={mobileOpen}
          onClose={() => setMobileOpen(false)}
          collapsed={sidebarCollapsed}
          onToggleCollapse={() => setSidebarCollapsed((value) => !value)}
        />
        <div className={`min-h-screen pt-[76px] transition-[padding] duration-300 ${sidebarCollapsed ? "lg:pl-[76px]" : "lg:pl-[220px]"}`}>
          <AppHeader
            onMenuClick={() => setMobileOpen(true)}
          />
          <main className="page-content w-full px-4">{children}</main>
        </div>
      </div>
    </AuthGate>
  );
}