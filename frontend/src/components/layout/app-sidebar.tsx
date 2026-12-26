"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Bell, CalendarDays, ChartNoAxesCombined, ClipboardList, Settings2, Workflow, X } from "lucide-react";
import { cn } from "@/lib/utils";
import { useAuthStore } from "@/stores/auth-store";
import type { Role } from "@/types/api";

const items: { label: string; href: string; icon: typeof ClipboardList; roles: Role[] }[] = [
  { label: "Yêu cầu công việc", href: "/work-requests", icon: ClipboardList, roles: ["COMPANY", "ADMIN", "STAFF", "CUSTOMER"] },
  { label: "Thông báo", href: "/notifications", icon: Bell, roles: ["COMPANY", "ADMIN", "STAFF", "CUSTOMER"] },
  { label: "Cài đặt", href: "/settings", icon: Settings2, roles: ["COMPANY", "ADMIN", "STAFF", "CUSTOMER"] },
];

export function AppSidebar({ mobileOpen, onClose }: { mobileOpen: boolean; onClose: () => void }) {
  const pathname = usePathname();
  const roles = useAuthStore((state) => state.roles);
  const visible = items.filter((item) => item.roles.some((role) => roles.includes(role)));
  return (
    <>
      {mobileOpen && <button aria-label="Close navigation" className="fixed inset-0 z-30 bg-slate-950/45 lg:hidden" onClick={onClose} />}
      <aside className={cn("fixed inset-y-0 left-0 z-40 flex w-[256px] flex-col bg-navy-950 text-white transition-transform lg:translate-x-0", mobileOpen ? "translate-x-0" : "-translate-x-full")}>
        <div className="flex h-[76px] items-center justify-between border-b border-white/10 px-5"><Link href="/work-requests" onClick={onClose} className="flex items-center gap-3"><div className="grid size-10 place-items-center rounded-xl bg-blue-600"><Workflow size={21} /></div><div><p className="text-sm font-bold tracking-wide">ATA <span className="text-blue-300">×</span> DTP+</p><p className="mt-0.5 text-[10px] tracking-wide text-slate-400">WORK MANAGEMENT</p></div></Link><button className="rounded-md p-1 text-slate-400 hover:bg-white/10 lg:hidden" onClick={onClose} aria-label="Close menu"><X size={18} /></button></div>
        <div className="px-4 pt-6"><p className="px-3 text-[10px] font-bold uppercase tracking-[.15em] text-slate-500">Không gian làm việc</p><nav className="mt-3 space-y-1">{visible.map(({ label, href, icon: Icon }) => { const active = pathname === href || pathname.startsWith(`${href}/`); return <Link key={href} href={href} onClick={onClose} className={cn("flex items-center gap-3 rounded-lg px-3 py-2.5 text-[13px] font-medium transition-colors", active ? "bg-white/10 text-white shadow-inner" : "text-slate-400 hover:bg-white/[.06] hover:text-slate-100")}><Icon size={17} strokeWidth={active ? 2.2 : 1.8} /><span>{label}</span>{active && <span className="ml-auto h-5 w-0.5 rounded-full bg-blue-400" />}</Link>; })}</nav></div>
        <div className="mt-auto p-4"><div className="rounded-xl border border-white/10 bg-white/[.04] p-3.5"><div className="flex items-center gap-2 text-xs font-semibold"><ChartNoAxesCombined size={15} className="text-blue-300" />Quy trình sản xuất</div><p className="mt-2 text-[11px] leading-5 text-slate-400">Theo dõi từng yêu cầu từ tiếp nhận đến bàn giao.</p></div><div className="mt-4 flex items-center gap-2 px-2 text-[10px] text-slate-500"><CalendarDays size={13} />Không gian làm việc theo phân quyền</div></div>
      </aside>
    </>
  );
}