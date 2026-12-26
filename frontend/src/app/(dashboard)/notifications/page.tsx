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

export default function NotificationsPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const now = new Date();
  const [section, setSection] = useState<"active" | "trash">("active");
  const [month, setMonth] = useState<number | "">("");
  const [year, setYear] = useState<number | "">("");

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
    <PageHeader title="Thông báo" description="Theo dõi hoạt động yêu cầu và quản lý thông báo." />
    <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
      <div className="flex gap-1 border-b border-line">
        <button onClick={() => setSection("active")} className={`border-b-2 px-4 py-2 text-xs font-bold ${section === "active" ? "border-brand-700 text-brand-700" : "border-transparent text-muted"}`}>Thông báo</button>
        <button onClick={() => setSection("trash")} className={`border-b-2 px-4 py-2 text-xs font-bold ${section === "trash" ? "border-brand-700 text-brand-700" : "border-transparent text-muted"}`}>Thùng rác</button>
      </div>
      {section === "active" && <Badge className="bg-blue-50 text-blue-700">{unreadCount} chưa đọc</Badge>}
    </div>
    <Card className="mb-4"><div className="grid gap-3 p-4 md:grid-cols-[180px_180px_auto]">
      <FormSelect label="Tháng" value={month === "" ? "" : String(month)} onChange={(event) => setMonth(event.target.value ? Number(event.target.value) : "")}>
        <option value="">Tất cả tháng</option>
        {Array.from({ length: 12 }, (_, index) => index + 1).map((value) => <option key={value} value={value}>Tháng {value}</option>)}
      </FormSelect>
      <FormSelect label="Năm" value={year === "" ? "" : String(year)} onChange={(event) => setYear(event.target.value ? Number(event.target.value) : "")}>
        <option value="">Tất cả năm</option>
        {Array.from({ length: 6 }, (_, offset) => now.getFullYear() - offset).map((value) => <option key={value} value={value}>{value}</option>)}
      </FormSelect>
      <Button variant="secondary" className="self-end" onClick={clearFilter}>Xóa bộ lọc</Button>
    </div></Card>
    <Card>{notifications.isPending ? <LoadingState label="Đang tải thông báo" /> : notifications.isError ? <ErrorState error={notifications.error} onRetry={() => void notifications.refetch()} /> : notifications.data?.length ? <div className="divide-y divide-line">{notifications.data.map((item) => <div key={item.id} className={`flex gap-3 px-5 py-4 ${item.read ? "" : "bg-blue-50/40"}`}>
      <div className={`mt-0.5 grid size-9 shrink-0 place-items-center rounded-xl ${item.read ? "bg-slate-100 text-slate-500" : "bg-blue-100 text-brand-700"}`}><Bell size={16} /></div>
      <div className="min-w-0 flex-1">
        <div className="flex flex-wrap items-center gap-2"><p className="text-sm font-bold text-ink">{item.title}</p>{item.senderRole && <Badge className={item.senderRole === "CUSTOMER" ? "bg-blue-50 text-blue-700" : "bg-orange-50 text-orange-700"}>{item.senderRole === "CUSTOMER" ? "KHÁCH HÀNG" : "CÔNG TY"}</Badge>}<Badge>{item.read ? "Đã đọc" : "Chưa đọc"}</Badge></div>
        <p className="mt-1 text-sm leading-5 text-slate-600">{item.message}</p>
        {(item.workRequestCode || item.workRequestTitle) && <p className="mt-2 text-xs font-semibold text-ink">{item.workRequestCode ? `${item.workRequestCode} · ` : ""}{item.workRequestTitle}</p>}
        <p className="mt-1 text-[11px] text-muted">{formatFullTimestamp(item.createdAt)}</p>
      </div>
      <div className="flex shrink-0 items-start gap-1">
        {section === "active" ? <>
          {item.workRequestId && <Button size="sm" variant="ghost" onClick={() => router.push(`/work-requests?selectedId=${item.workRequestId}`)}><ExternalLink size={14} /><span className="hidden sm:inline">Mở</span></Button>}
          {item.read ? <Button size="icon" variant="ghost" onClick={() => markUnread.mutate(item.id)} disabled={markUnread.isPending} aria-label="Đánh dấu chưa đọc"><Mail size={16} /></Button> : <Button size="icon" variant="ghost" onClick={() => markRead.mutate(item.id)} disabled={markRead.isPending} aria-label="Đánh dấu đã đọc"><Check size={16} /></Button>}
          <Button size="icon" variant="ghost" onClick={() => moveToTrash.mutate(item.id)} disabled={moveToTrash.isPending} aria-label="Chuyển vào thùng rác"><Trash2 size={16} /></Button>
        </> : <>
          <Button size="icon" variant="ghost" onClick={() => restore.mutate(item.id)} disabled={restore.isPending} aria-label="Khôi phục"><RotateCcw size={16} /></Button>
          <Button size="icon" variant="ghost" onClick={() => { if (window.confirm("Xóa vĩnh viễn thông báo này?")) permanentDelete.mutate(item.id); }} disabled={permanentDelete.isPending} aria-label="Xóa vĩnh viễn"><Trash2 size={16} /></Button>
        </>}
      </div>
    </div>)}</div> : <EmptyState title={section === "trash" ? "Thùng rác trống" : "Không có thông báo"} description={section === "trash" ? "Thông báo đã xóa sẽ xuất hiện tại đây." : "Thông báo mới sẽ xuất hiện tại đây."} />}</Card>
  </>;
}
