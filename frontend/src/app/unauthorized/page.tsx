"use client";

import Link from "next/link";
import { ShieldX } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useAuthStore } from "@/stores/auth-store";

export default function UnauthorizedPage() {
  const roles = useAuthStore((state) => state.roles);
  const hasAdminRole = roles.includes("ADMIN");
  const destination = hasAdminRole ? "/admin/users" : "/work-requests";
  return <main className="grid min-h-screen place-items-center px-6"><div className="max-w-md text-center"><div className="mx-auto mb-4 grid size-14 place-items-center rounded-2xl bg-red-50 text-red-600"><ShieldX /></div><h1 className="text-2xl font-bold">アクセスが制限されています</h1><p className="mt-2 text-sm leading-6 text-muted">このアカウントには対象画面へのアクセス権限がありません。誤りの場合はシステム管理者へお問い合わせください。</p><Button asChild className="mt-6"><Link href={destination}>{hasAdminRole ? "管理画面へ戻る" : "作業依頼へ戻る"}</Link></Button></div></main>;
}