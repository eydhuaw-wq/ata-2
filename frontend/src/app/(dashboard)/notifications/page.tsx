"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell, Check, ExternalLink, Mail, RotateCcw, Trash2 } from "lucide-react";
import { notificationsApi } from "@/features/notifications/notifications.api";
import { PageHeader } from "@/components/ui/page-header";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card } from "@/components/ui/card";
import { FormSelect } from "@/components/ui/form-field";
import { EmptyState, ErrorState, LoadingState } from "@/components/ui/feedback";
import { formatFullTimestamp } from "@/lib/utils";
import { toJapaneseMessage } from "@/lib/api/client";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";

export default function NotificationsPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const now = new Date();
  const [section, setSection] = useState<"active" | "trash">("active");
  const [month, setMonth] = useState<number | "">("");
  const [year, setYear] = useState<number | "">("");
  const [deleteTarget, setDeleteTarget] = useState<{ id: number; title: string } | null>(null);

  const notifications = useQuery({
    queryKey: ["notifications", section, month, year],
    queryFn: () => section === "trash"
      ? notificationsApi.trash(month || undefined, year || undefined)
      : notificationsApi.filtered(month || undefined, year || undefined),
    refetchInterval: 30_000,
  });
  const refresh = async () => {
    await queryClient.invalidateQueries({ queryKey: ["notifications"] });
  };
  const markRead = useMutation({ mutationFn: notificationsApi.markRead, onSuccess: refresh });
  const markUnread = useMutation({ mutationFn: notificationsApi.markUnread, onSuccess: refresh });
  const moveToTrash = useMutation({ mutationFn: notificationsApi.moveToTrash, onSuccess: refresh });
  const restore = useMutation({ mutationFn: notificationsApi.restore, onSuccess: refresh });
  const permanentDelete = useMutation({
    mutationFn: notificationsApi.permanentDelete,
    onSuccess: refresh,
  });

  const clearFilter = () => {
    setMonth("");
    setYear("");
  };
  const unreadCount = section === "active"
    ? (notifications.data ?? []).filter((item) => !item.read).length
    : 0;

  return <>
    <PageHeader title="通知" description="作業依頼に関する通知を確認・管理します。" />
    <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
      <div className="flex gap-1 border-b border-line">
        <button onClick={() => setSection("active")} className={`border-b-2 px-4 py-2 text-xs font-bold ${section === "active" ? "border-brand-700 text-brand-700" : "border-transparent text-muted"}`}>通知</button>
        <button onClick={() => setSection("trash")} className={`border-b-2 px-4 py-2 text-xs font-bold ${section === "trash" ? "border-brand-700 text-brand-700" : "border-transparent text-muted"}`}>ゴミ箱</button>
      </div>
      {section === "active" && <Badge className="bg-blue-50 text-blue-700">{unreadCount} 件未読</Badge>}
    </div>
    <Card className="mb-4"><div className="grid gap-3 p-4 md:grid-cols-[180px_180px_auto]">
      <FormSelect label="月" value={month === "" ? "" : String(month)} onChange={(event) => setMonth(event.target.value ? Number(event.target.value) : "")}>
        <option value="">全期間</option>
        {Array.from({ length: 12 }, (_, index) => index + 1).map((value) => <option key={value} value={value}>{value}月</option>)}
      </FormSelect>
      <FormSelect label="年" value={year === "" ? "" : String(year)} onChange={(event) => setYear(event.target.value ? Number(event.target.value) : "")}>
        <option value="">全期間</option>
        {Array.from({ length: 6 }, (_, offset) => now.getFullYear() - offset).map((value) => <option key={value} value={value}>{value}</option>)}
      </FormSelect>
      <Button variant="secondary" className="self-end" onClick={clearFilter}>リセット</Button>
    </div></Card>
    <Card>{notifications.isPending ? <LoadingState label="通知を読み込み中" /> : notifications.isError ? <ErrorState error={notifications.error} onRetry={() => void notifications.refetch()} /> : notifications.data?.length ? <div className="divide-y divide-line">{notifications.data.map((item) => <div key={item.id} onClick={() => { if (section === "active" && item.workRequestId) router.push(`/work-requests?selectedId=${item.workRequestId}`); }} className={`flex gap-3 px-5 py-4 ${section === "active" && item.workRequestId ? "cursor-pointer" : ""} ${item.read ? "" : "bg-blue-50/40"}`}>
      <div className={`mt-0.5 grid size-9 shrink-0 place-items-center rounded-xl ${item.read ? "bg-slate-100 text-slate-500" : "bg-blue-100 text-brand-700"}`}><Bell size={16} /></div>
      <div className="min-w-0 flex-1">
        <div className="flex flex-wrap items-center gap-2"><p className="text-sm font-bold text-ink">{toJapaneseMessage(item.title)}</p>{item.senderRole && <Badge className={item.senderRole === "CUSTOMER" ? "bg-blue-50 text-blue-700" : "bg-orange-50 text-orange-700"}>{item.senderRole === "CUSTOMER" ? "顧客" : "会社"}</Badge>}<Badge>{item.read ? "既読" : "未読"}</Badge></div>
        <p className="mt-1 text-sm leading-5 text-slate-600">{toJapaneseMessage(item.message)}</p>
        {(item.workRequestCode || item.workRequestTitle) && <p className="mt-2 text-xs font-semibold text-ink">{item.workRequestCode ? `${item.workRequestCode} · ` : ""}{item.workRequestTitle}</p>}
        <p className="mt-1 text-[11px] text-muted">{formatFullTimestamp(item.createdAt)}</p>
      </div>
      <div className="flex shrink-0 items-start gap-1" onClick={(event) => event.stopPropagation()}>
        {section === "active" ? <>
          {item.workRequestId && <Button size="sm" variant="ghost" onClick={() => router.push(`/work-requests?selectedId=${item.workRequestId}`)}><ExternalLink size={14} /><span className="hidden sm:inline">開く</span></Button>}
          {item.read ? <Button size="icon" variant="ghost" onClick={() => markUnread.mutate(item.id)} disabled={markUnread.isPending} aria-label="未読にする"><Mail size={16} /></Button> : <Button size="icon" variant="ghost" onClick={() => markRead.mutate(item.id)} disabled={markRead.isPending} aria-label="既読にする"><Check size={16} /></Button>}
          <Button size="icon" variant="ghost" onClick={() => moveToTrash.mutate(item.id)} disabled={moveToTrash.isPending} aria-label="ゴミ箱へ移動"><Trash2 size={16} /></Button>
        </> : <>
          <Button size="icon" variant="ghost" onClick={() => restore.mutate(item.id)} disabled={restore.isPending} aria-label="復元"><RotateCcw size={16} /></Button>
          <Button size="icon" variant="ghost" onClick={() => setDeleteTarget({ id: item.id, title: toJapaneseMessage(item.title) })} disabled={permanentDelete.isPending} aria-label="完全に削除"><Trash2 size={16} /></Button>
        </>}
      </div>
    </div>)}</div> : <EmptyState title={section === "trash" ? "ゴミ箱は空です" : "通知はありません"} description={section === "trash" ? "削除した通知がここに表示されます。" : "新しい通知がここに表示されます。"} />}</Card>
    <ConfirmDialog
      open={deleteTarget !== null}
      title="通知を完全に削除しますか？"
      description={deleteTarget ? `「${deleteTarget.title}」を完全に削除します。` : ""}
      pending={permanentDelete.isPending}
      onOpenChange={(open) => {
        if (!open) setDeleteTarget(null);
      }}
      onConfirm={() => {
        if (deleteTarget) {
          permanentDelete.mutate(deleteTarget.id, {
            onSuccess: () => setDeleteTarget(null),
          });
        }
      }}
    />
  </>;
}
