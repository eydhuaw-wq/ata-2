"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuthStore } from "@/stores/auth-store";

export default function HomePage() {
  const router = useRouter();
  const { token, hydrated } = useAuthStore();
  useEffect(() => {
    if (hydrated) router.replace(token ? "/work-requests" : "/login");
  }, [hydrated, router, token]);
  return <div className="grid min-h-screen place-items-center text-sm text-muted">画面を読み込み中...</div>;
}