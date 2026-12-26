import { AlertCircle, LoaderCircle } from "lucide-react";
import { getErrorMessage } from "@/lib/api/client";

export function LoadingState({ label = "Đang tải" }: { label?: string }) {
  return <div className="flex items-center justify-center gap-2 py-12 text-sm text-muted"><LoaderCircle size={17} className="animate-spin" />{label}…</div>;
}

export function ErrorState({ error, onRetry }: { error: unknown; onRetry?: () => void }) {
  return (
    <div role="alert" className="flex flex-col items-center gap-3 px-5 py-10 text-center">
      <AlertCircle className="text-red-500" size={22} />
      <p className="max-w-lg text-sm text-slate-600">{getErrorMessage(error)}</p>
      {onRetry && <button className="text-sm font-semibold text-brand-700 hover:underline" onClick={onRetry}>Thử lại</button>}
    </div>
  );
}

export function EmptyState({ title, description }: { title: string; description: string }) {
  return <div className="px-5 py-12 text-center"><p className="text-sm font-semibold text-ink">{title}</p><p className="mt-1 text-sm text-muted">{description}</p></div>;
}

export function FieldError({ children }: { children?: React.ReactNode }) {
  return children ? <span className="text-xs font-medium text-red-600">{children}</span> : null;
}