"use client";

import Link from "next/link";
import Image from "next/image";
import { usePathname, useRouter } from "next/navigation";
import { useRef, useState } from "react";
import { Bell, ChevronDown, Menu, UserRound } from "lucide-react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Button } from "@/components/ui/button";
import { notificationsApi } from "@/features/notifications/notifications.api";
import { useAuthStore } from "@/stores/auth-store";
import { useRealtimeNotifications } from "@/hooks/use-realtime-notifications";
import { formatFullTimestamp } from "@/lib/utils";
import { toJapaneseMessage } from "@/lib/api/client";

const titles: Record<string, string> = {
  "/admin": "統計情報",
  "/admin/users": "ユーザー管理",
  "/admin/companies": "企業管理",
  "/work-requests": "作業依頼",
  "/statistics": "",
  "/notifications": "",
  "/settings": "",
};

export function AppHeader({ onMenuClick }: { onMenuClick: () => void }) {
  useRealtimeNotifications();
  const pathname = usePathname();
  const router = useRouter();
  const [notificationOpen, setNotificationOpen] = useState(false);
  const notificationCloseTimer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const openNotifications = () => {
    if (notificationCloseTimer.current) clearTimeout(notificationCloseTimer.current);
    setNotificationOpen(true);
  };
  const scheduleNotificationClose = () => {
    if (notificationCloseTimer.current) clearTimeout(notificationCloseTimer.current);
    notificationCloseTimer.current = setTimeout(() => setNotificationOpen(false), 180);
  };
  const username = useAuthStore((state) => state.username);
  const roles = useAuthStore((state) => state.roles);
  const clearSession = useAuthStore((state) => state.clearSession);
  const queryClient = useQueryClient();
  const unread = useQuery({
    queryKey: ["notifications", "unread-count"],
    queryFn: notificationsApi.unreadCount,
    refetchInterval: 30_000,
    enabled: Boolean(username),
  });
  const notifications = useQuery({
    queryKey: ["notifications", "header"],
    queryFn: notificationsApi.list,
    refetchInterval: 30_000,
    enabled: Boolean(username),
  });
  const markRead = useMutation({
    mutationFn: notificationsApi.markRead,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["notifications"] });
    },
  });
  const label = titles[pathname] ?? "";
  const initials = (username ?? "U").slice(0, 1).toUpperCase();
  const primaryRole = roles.includes("ADMIN")
    ? "会社"
    : roles.includes("STAFF") ? "会社" : roles.includes("CUSTOMER") ? "顧客" : "メンバー";
  const unreadCount = unread.data ?? 0;

  return (
    <header className="fixed inset-x-0 top-0 z-50 flex h-[76px] items-center justify-between border-b border-line bg-white/95 px-4 backdrop-blur md:px-8">
      <div
        className="absolute left-0 top-0 flex h-[76px] w-[180px] items-center justify-center bg-white pl-[5px] lg:w-[220px]"
      >
        <Image
          src="/ATAxDTP.png"
          alt="ATA×DTP+"
          width={224}
          height={39}
          className="h-9 w-[150px] object-contain lg:h-11 lg:w-[220px]"
          priority
        />
      </div>
      <div className="flex min-w-0 items-center gap-3 pl-[180px] lg:pl-[220px]">
        <Button variant="ghost" size="icon" className="lg:hidden" onClick={onMenuClick} aria-label="ナビゲーションを開く"><Menu size={19} /></Button>
        {pathname !== "/work-requests" && label && (
          <h2 className="truncate text-[15px] font-bold text-ink">{label}</h2>
        )}
      </div>
      <div className="flex items-center gap-2 md:gap-3">
        <div
          className="relative"
          onMouseEnter={openNotifications}
          onMouseLeave={scheduleNotificationClose}
        >
          <button
            type="button"
            className="relative grid size-9 cursor-pointer place-items-center rounded-lg text-slate-500 hover:bg-slate-100"
            aria-label="通知"
            aria-expanded={notificationOpen}
            onClick={() => setNotificationOpen((open) => !open)}
          >
            <Bell size={18} />
            {unreadCount > 0 && (
              <span className="absolute -right-1 -top-1 min-w-[18px] rounded-full bg-red-500 px-1 text-center text-[10px] leading-[18px] text-white shadow-sm ring-2 ring-white">
                {unreadCount > 99 ? "99+" : unreadCount}
              </span>
            )}
          </button>
          {notificationOpen && (
            <div
              className="absolute right-0 top-9 z-30 w-[min(380px,calc(100vw-32px))] overflow-hidden rounded-xl border border-line bg-white shadow-lg"
              onMouseEnter={openNotifications}
              onMouseLeave={scheduleNotificationClose}
            >
              <div className="flex items-center justify-between border-b border-line px-4 py-3">
                <p className="text-xs font-bold text-ink">通知</p>
                <Link href="/notifications" className="text-xs font-semibold text-brand-700">すべて表示</Link>
              </div>
              <div className="max-h-[420px] overflow-y-auto">
                {notifications.isPending ? (
                  <div className="p-4 text-xs text-muted">通知を読み込み中...</div>
                ) : notifications.data?.filter((item) => !item.deleted).slice(0, 8).length ? (
                  notifications.data?.filter((item) => !item.deleted).slice(0, 8).map((item) => (
                    <button
                      key={item.id}
                      type="button"
                      className={`w-full border-b border-line px-4 py-3 text-left last:border-0 ${item.read ? "hover:bg-slate-50" : "bg-blue-50/50 hover:bg-blue-50"}`}
                      onClick={() => {
                        if (!item.read) markRead.mutate(item.id);
                        setNotificationOpen(false);
                        router.push(item.workRequestId ? `/work-requests?selectedId=${item.workRequestId}` : "/work-requests");
                      }}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <p className="text-xs font-bold text-ink">{toJapaneseMessage(item.title)}</p>
                        {!item.read && <span className="mt-1 size-2 shrink-0 rounded-full bg-blue-500" />}
                      </div>
                      <p className="mt-1 line-clamp-2 text-xs leading-5 text-slate-600">{toJapaneseMessage(item.message)}</p>
                      <p className="mt-1 text-[10px] text-muted">{formatFullTimestamp(item.createdAt)}</p>
                    </button>
                  ))
                ) : (
                  <div className="p-5 text-center text-xs text-muted">通知はありません</div>
                )}
              </div>
            </div>
          )}
        </div>
        <div className="hidden h-8 w-px bg-line sm:block" />
        <div className="flex items-center gap-2">
          <div className="grid size-9 place-items-center rounded-full bg-brand-100 text-xs font-bold text-brand-700">{initials}</div>
          <div className="hidden max-w-[160px] sm:block"><p className="truncate text-xs font-semibold text-ink">{username}</p><p className="text-[10px] text-muted">{primaryRole}</p></div>
          <details className="relative">
            <summary className="grid size-7 cursor-pointer list-none place-items-center rounded-md text-muted hover:bg-slate-100"><ChevronDown size={15} /></summary>
            <div className="absolute right-0 top-9 z-30 w-48 rounded-xl border border-line bg-white p-1.5 shadow-lg">
              <Link className="flex items-center gap-2 rounded-lg px-3 py-2 text-xs text-slate-700 hover:bg-slate-50" href="/settings"><UserRound size={14} />アカウント設定</Link>
              <button className="w-full rounded-lg px-3 py-2 text-left text-xs font-semibold text-red-600 hover:bg-red-50" onClick={() => { clearSession(); router.replace("/login"); }}>ログアウト</button>
            </div>
          </details>
        </div>
      </div>
    </header>
  );
}
