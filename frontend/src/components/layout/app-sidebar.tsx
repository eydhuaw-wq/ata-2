"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Bell, Building2, CalendarDays, ChartNoAxesCombined, ChevronLeft, ChevronRight, ClipboardList, Settings2, Users, X } from "lucide-react";
import { cn } from "@/lib/utils";
import { useAuthStore } from "@/stores/auth-store";
import type { Role } from "@/types/api";

const items: { label: string; href: string; icon: typeof ClipboardList; roles: Role[] }[] = [
  { label: "統計情報", href: "/admin", icon: ChartNoAxesCombined, roles: ["ADMIN"] },
  { label: "統計", href: "/statistics", icon: ChartNoAxesCombined, roles: ["ADMIN", "STAFF", "CUSTOMER"] },
  { label: "ユーザー管理", href: "/admin/users", icon: Users, roles: ["ADMIN"] },
  { label: "企業管理", href: "/admin/companies", icon: Building2, roles: ["ADMIN"] },
  { label: "作業依頼", href: "/work-requests", icon: ClipboardList, roles: ["STAFF", "CUSTOMER"] },
  { label: "通知", href: "/notifications", icon: Bell, roles: ["STAFF", "CUSTOMER"] },
  { label: "設定", href: "/settings", icon: Settings2, roles: ["CUSTOMER"] },
];

export function AppSidebar({
  mobileOpen,
  onClose,
  collapsed,
  onToggleCollapse,
}: {
  mobileOpen: boolean;
  onClose: () => void;
  collapsed: boolean;
  onToggleCollapse: () => void;
}) {
  const pathname = usePathname();
  const roles = useAuthStore((state) => state.roles);
  const visible = items.filter((item) => item.roles.some((role) => roles.includes(role)));
  return (
    <>
      {mobileOpen && <button aria-label="ナビゲーションを閉じる" className="fixed inset-0 z-30 bg-slate-950/45 lg:hidden" onClick={onClose} />}
      <aside className={cn("fixed bottom-0 left-0 top-[76px] z-40 flex flex-col border-r border-line bg-white text-slate-700 transition-[width,transform] duration-300 lg:translate-x-0", collapsed ? "w-[76px]" : "w-[220px]", mobileOpen ? "translate-x-0" : "-translate-x-full")}>
        <div className="flex h-10 items-center justify-end px-3 lg:hidden">
          <button className="rounded-md p-1 text-slate-400 hover:bg-white/10" onClick={onClose} aria-label="メニューを閉じる"><X size={18} /></button>
        </div>
        <button type="button" onClick={onToggleCollapse} className="absolute -right-3 top-4 hidden size-7 place-items-center rounded-full border border-line bg-white text-slate-600 shadow lg:grid" aria-label={collapsed ? "サイドバーを展開" : "サイドバーを折りたたむ"}>
          {collapsed ? <ChevronRight size={15} /> : <ChevronLeft size={15} />}
        </button>
        <div className={cn("pt-4", collapsed ? "px-3" : "px-4")}>
          <nav className="mt-3 space-y-1">
            {visible.map(({ label, href, icon: Icon }) => {
              const active = pathname === href || pathname.startsWith(`${href}/`);
              return (
                <Link key={href} href={href} title={collapsed ? label : undefined} onClick={onClose} className={cn("flex items-center rounded-lg py-2.5 text-[13px] font-medium transition-colors", collapsed ? "justify-center px-2" : "gap-3 px-3", active ? "bg-orange-50 text-orange-700 shadow-inner" : "text-slate-500 hover:bg-orange-50/70 hover:text-orange-700")}>
                  <Icon size={17} strokeWidth={active ? 2.2 : 1.8} />
                  {!collapsed && <span>{label}</span>}
                  {!collapsed && active && <span className="ml-auto h-5 w-0.5 rounded-full bg-orange-500" />}
                </Link>
              );
            })}
          </nav>
        </div>
        {!collapsed && <div className="mt-auto p-4"><div className="rounded-xl border border-orange-100 bg-orange-50 p-3.5"><div className="flex items-center gap-2 text-xs font-semibold text-orange-800"><ChartNoAxesCombined size={15} className="text-orange-500" />製造プロセス</div><p className="mt-2 text-[11px] leading-5 text-slate-500">受付から納品まで各依頼を管理します。</p></div><div className="mt-4 flex items-center gap-2 px-2 text-[10px] text-slate-400"><CalendarDays size={13} />権限に基づく作業環境</div></div>}
      </aside>
    </>
  );
}
