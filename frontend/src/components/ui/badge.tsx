import { cn } from "@/lib/utils";
import type { RequestStatus } from "@/types/api";

const statusClasses: Record<RequestStatus, string> = {
  ATA_INPUT: "bg-blue-50 text-blue-700 ring-blue-200",
  ATA_CORRECTING: "bg-purple-50 text-purple-700 ring-purple-200",
  ATA_INTERNAL_1: "bg-purple-50 text-purple-700 ring-purple-200",
  ATA_INTERNAL_2: "bg-purple-50 text-purple-700 ring-purple-200",
  ATA_INTERNAL_3: "bg-purple-50 text-purple-700 ring-purple-200",
  ATA_INTERNAL_4: "bg-purple-50 text-purple-700 ring-purple-200",
  ATA_COMPLETED: "bg-emerald-50 text-emerald-700 ring-emerald-200",
  DTP_RECEIVED_PENDING: "bg-indigo-50 text-indigo-700 ring-indigo-200",
  DTP_IN_PROGRESS: "bg-orange-50 text-orange-700 ring-orange-200",
  DTP_DELIVERED: "bg-cyan-50 text-cyan-700 ring-cyan-200",
};

export function StatusBadge({ status, className }: { status: RequestStatus; className?: string }) {
  const labels: Record<RequestStatus, string> = {
    ATA_INPUT: "受付済み",
    ATA_CORRECTING: "差し戻し",
    ATA_INTERNAL_1: "内校１",
    ATA_INTERNAL_2: "内校２",
    ATA_INTERNAL_3: "内校３",
    ATA_INTERNAL_4: "内校４",
    ATA_COMPLETED: "完了",
    DTP_RECEIVED_PENDING: "受注済み",
    DTP_IN_PROGRESS: "対応中",
    DTP_DELIVERED: "納品済み",
  };
  return <span className={cn("inline-flex whitespace-nowrap rounded-full px-2.5 py-1 text-[11px] font-bold ring-1 ring-inset", statusClasses[status], className)}>{labels[status]}</span>;
}

export function Badge({ children, className }: { children: React.ReactNode; className?: string }) {
  return <span className={cn("inline-flex items-center rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-600", className)}>{children}</span>;
}