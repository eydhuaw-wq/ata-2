"use client";

import { KeyRound, LockKeyhole, Mail, ShieldCheck, UserRound } from "lucide-react";
import { useAuthStore } from "@/stores/auth-store";
import { PageHeader } from "@/components/ui/page-header";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

export default function SettingsPage() {
  const email = useAuthStore((state) => state.email);
  const roles = useAuthStore((state) => state.roles);
  return <>
    <PageHeader title="Cài đặt" description="Xem thông tin tài khoản và bảo mật của phiên đăng nhập." />
    <div className="grid max-w-4xl gap-5 lg:grid-cols-[1.15fr_.85fr]"><Card><CardHeader><CardTitle>Thông tin tài khoản</CardTitle><UserRound className="text-brand-700" size={18} /></CardHeader><CardContent className="space-y-4"><InfoRow icon={Mail} label="Email" value={email ?? "Không xác định"} /><div className="flex items-start gap-3 border-t border-line pt-4"><ShieldCheck size={16} className="mt-0.5 text-brand-700" /><div className="flex-1"><p className="text-xs font-semibold text-muted">Token roles</p><div className="mt-2 flex flex-wrap gap-1.5">{roles.length ? roles.map((role) => <Badge key={role}>{role}</Badge>) : <span className="text-sm text-ink">No role claim found</span>}</div></div></div><p className="rounded-lg bg-amber-50 p-3 text-xs leading-5 text-amber-800">The authentication API returns only a JWT, not a current-user profile. Full name and organization cannot be loaded from a profile endpoint.</p></CardContent></Card>
      <Card><CardHeader><CardTitle>Session security</CardTitle><LockKeyhole className="text-emerald-700" size={18} /></CardHeader><CardContent className="space-y-4"><InfoRow icon={KeyRound} label="Authentication" value="JWT Bearer token" /><InfoRow icon={LockKeyhole} label="Storage" value="Browser session storage" /><InfoRow icon={ShieldCheck} label="Authorization" value="Verified by the backend on every API request" /><p className="rounded-lg bg-slate-50 p-3 text-xs leading-5 text-muted">This frontend does not offer password reset or change-password actions because the backend does not expose those endpoints. Sign out from the account menu to clear this browser session.</p></CardContent></Card></div>
  </>;
}

function InfoRow({ icon: Icon, label, value }: { icon: typeof Mail; label: string; value: string }) {
  return <div className="flex items-center gap-3 border-b border-line pb-4 last:border-0"><div className="grid size-8 place-items-center rounded-lg bg-slate-50 text-slate-500"><Icon size={15} /></div><div><p className="text-[10px] font-semibold text-muted">{label}</p><p className="mt-0.5 text-sm font-semibold text-ink">{value}</p></div></div>;
}