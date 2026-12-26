import { cn } from "@/lib/utils";
import type { RequestStatus } from "@/types/api";

const statusClasses: Record<RequestStatus, string> = {
  SUBMITTED: "bg-blue-50 text-blue-700 ring-blue-200",
  ACCEPTED: "bg-indigo-50 text-indigo-700 ring-indigo-200",
  IN_PROGRESS: "bg-orange-50 text-orange-700 ring-orange-200",
  REVIEWING: "bg-purple-50 text-purple-700 ring-purple-200",
  DELIVERED: "bg-cyan-50 text-cyan-700 ring-cyan-200",
  REVISION_REQUESTED: "bg-red-50 text-red-700 ring-red-200",
  COMPLETED: "bg-emerald-50 text-emerald-700 ring-emerald-200",
  CANCELLED: "bg-slate-100 text-slate-600 ring-slate-200",
};

export function StatusBadge({ status, className }: { status: RequestStatus; className?: string }) {
  const labels: Record<RequestStatus, string> = {
    SUBMITTED: "Đã gửi",
    ACCEPTED: "Đã tiếp nhận",
    IN_PROGRESS: "Đang xử lý",
    REVIEWING: "Đang kiểm tra",
    DELIVERED: "Đã bàn giao",
    REVISION_REQUESTED: "Yêu cầu chỉnh sửa",
    COMPLETED: "Hoàn thành",
    CANCELLED: "Đã hủy",
  };
  return <span className={cn("inline-flex whitespace-nowrap rounded-full px-2.5 py-1 text-[11px] font-bold ring-1 ring-inset", statusClasses[status], className)}>{labels[status]}</span>;
}

export function Badge({ children, className }: { children: React.ReactNode; className?: string }) {
  return <span className={cn("inline-flex items-center rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-600", className)}>{children}</span>;
}