"use client";

import { Suspense, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation } from "@tanstack/react-query";
import { useRouter, useSearchParams } from "next/navigation";
import { Eye, EyeOff, LockKeyhole, MoveRight, Workflow } from "lucide-react";
import { login } from "@/features/auth/auth.api";
import { getErrorMessage } from "@/lib/api/client";
import { useAuthStore } from "@/stores/auth-store";
import { Button } from "@/components/ui/button";
import { toast } from "sonner";

const schema = z.object({ username: z.string().trim().min(1, "Vui lòng nhập username"), password: z.string().min(1, "Vui lòng nhập mật khẩu") });
type LoginValues = z.infer<typeof schema>;

export default function LoginPage() {
  return <Suspense fallback={<div className="grid min-h-screen place-items-center text-sm text-muted">Đang tải trang đăng nhập…</div>}><LoginForm /></Suspense>;
}

function LoginForm() {
  const router = useRouter();
  const params = useSearchParams();
  const saveSession = useAuthStore((state) => state.saveSession);
  const [showPassword, setShowPassword] = useState(false);
  const form = useForm<LoginValues>({ resolver: zodResolver(schema), defaultValues: { username: "", password: "" } });
  const mutation = useMutation({
    mutationFn: (values: LoginValues) => login(values.username.trim(), values.password),
    onSuccess: (response, values) => {
      saveSession(response, values.username.trim());
      toast.success("Login successful");
      const requestedPath = params.get("next");
      router.replace(requestedPath?.startsWith("/") && !requestedPath.startsWith("//") && !requestedPath.includes("\\") ? requestedPath : "/work-requests");
    },
    onError: (error) => {
      toast.error(getErrorMessage(error) || "Invalid username or password");
    },
  });

  return (
    <main className="grid min-h-screen bg-white lg:grid-cols-[1.05fr_.95fr]">
      <section className="relative hidden overflow-hidden bg-navy-950 px-12 py-10 text-white lg:flex lg:flex-col lg:justify-between xl:px-20">
        <div className="absolute -right-36 -top-32 size-[520px] rounded-full border border-white/10" />
        <div className="absolute -right-16 -top-12 size-[340px] rounded-full border border-white/10" />
        <div className="relative flex items-center gap-3"><div className="grid size-11 place-items-center rounded-xl bg-blue-500"><Workflow size={22} /></div><div><p className="font-bold tracking-wide">ATA <span className="text-blue-300">×</span> DTP+</p><p className="text-xs text-slate-400">Không gian làm việc sản xuất</p></div></div>
        <div className="relative max-w-xl pb-8"><p className="mb-4 text-xs font-bold uppercase tracking-[.22em] text-blue-300">Làm việc đồng bộ</p><h1 className="text-4xl font-semibold leading-tight xl:text-5xl">Con đường rõ ràng từ yêu cầu đến bàn giao.</h1><p className="mt-5 max-w-lg text-base leading-7 text-slate-300">Một không gian làm việc tập trung để các đội sản xuất phối hợp, theo dõi công việc và bàn giao tự tin.</p><div className="mt-10 flex items-center gap-3 text-sm text-slate-300"><span className="size-2 rounded-full bg-emerald-400" /> Truy cập không gian làm việc an toàn</div></div>
        <p className="relative text-xs text-slate-500">© {new Date().getFullYear()} ATA / DTP+ Work Management</p>
      </section>
      <section className="flex items-center justify-center px-6 py-12">
        <div className="w-full max-w-[410px]">
          <div className="mb-9 flex items-center gap-3 lg:hidden"><div className="grid size-10 place-items-center rounded-xl bg-navy-900 text-white"><Workflow size={20} /></div><div><p className="font-bold">ATA <span className="text-brand-600">×</span> DTP+</p><p className="text-xs text-muted">Không gian làm việc sản xuất</p></div></div>
          <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[.16em] text-brand-700">Chào mừng trở lại</p><h2 className="mt-2 text-3xl font-bold tracking-tight text-ink">Đăng nhập tài khoản</h2><p className="mt-2 text-sm text-muted">Nhập thông tin đăng nhập công việc để tiếp tục.</p></div>
          {params.get("expired") && <div role="status" className="mb-5 rounded-lg border border-amber-200 bg-amber-50 px-3 py-2.5 text-sm text-amber-800">Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.</div>}
          {mutation.isError && <div role="alert" className="mb-5 rounded-lg border border-red-200 bg-red-50 px-3 py-2.5 text-sm text-red-700">{getErrorMessage(mutation.error)}</div>}
          <form className="space-y-5" onSubmit={form.handleSubmit((values) => mutation.mutate(values))}>
            <label className="field">Tên đăng nhập<input type="text" autoComplete="username" placeholder="Nhập username" {...form.register("username")} />{form.formState.errors.username && <span className="text-xs text-red-600">{form.formState.errors.username.message}</span>}</label>
            <label className="field">Mật khẩu<div className="relative"><input className="pr-11" type={showPassword ? "text" : "password"} autoComplete="current-password" placeholder="Nhập mật khẩu" {...form.register("password")} /><button type="button" className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink" onClick={() => setShowPassword((value) => !value)} aria-label={showPassword ? "Ẩn mật khẩu" : "Hiện mật khẩu"}>{showPassword ? <EyeOff size={17} /> : <Eye size={17} />}</button></div>{form.formState.errors.password && <span className="text-xs text-red-600">{form.formState.errors.password.message}</span>}</label>
            <Button className="w-full" type="submit" disabled={mutation.isPending}>{mutation.isPending ? <><LockKeyhole size={16} className="animate-pulse" />Đang đăng nhập…</> : <>Đăng nhập<MoveRight size={16} /></>}</Button>
          </form>
          <div className="mt-7 flex items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 p-3.5 text-xs leading-5 text-muted"><LockKeyhole size={15} className="shrink-0 text-brand-700" />Phiên đăng nhập được lưu trong trình duyệt và sẽ được xóa khi bạn đăng xuất hoặc đóng tab.</div>
          <p className="mt-8 text-center text-xs text-slate-400">Cần cấp tài khoản? Hãy liên hệ quản trị viên.</p>
        </div>
      </section>
    </main>
  );
}