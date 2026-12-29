"use client";

import { Suspense, useState } from "react";
import Image from "next/image";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation } from "@tanstack/react-query";
import { useRouter, useSearchParams } from "next/navigation";
import { Eye, EyeOff, LockKeyhole, MoveRight } from "lucide-react";
import { login } from "@/features/auth/auth.api";
import { getErrorMessage } from "@/lib/api/client";
import { useAuthStore } from "@/stores/auth-store";
import { Button } from "@/components/ui/button";
import { toast } from "sonner";

const schema = z.object({ username: z.string().trim().min(1, "ユーザー名を入力してください"), password: z.string().min(1, "パスワードを入力してください") });
type LoginValues = z.infer<typeof schema>;

export default function LoginPage() {
  return <Suspense fallback={<div className="grid min-h-screen place-items-center text-sm text-muted">ログイン画面を読み込み中...</div>}><LoginForm /></Suspense>;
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
      toast.success("ログインしました");
      const requestedPath = params.get("next");
      router.replace(requestedPath?.startsWith("/") && !requestedPath.startsWith("//") && !requestedPath.includes("\\") ? requestedPath : "/work-requests");
    },
    onError: (error) => {
      toast.error(getErrorMessage(error) || "ユーザー名またはパスワードが正しくありません");
    },
  });

  return (
    <main className="grid min-h-screen place-items-center bg-slate-50 px-6 py-12">
      <section className="w-full">
        <div className="mx-auto w-full max-w-[410px] rounded-2xl border border-slate-200 bg-white p-8 shadow-[0_20px_50px_-20px_rgba(15,23,42,0.35)]">
          <div className="mb-9 flex justify-center">
            <Image src="/ATAxDTP.png" alt="ATA×DTP+" width={224} height={38} className="h-auto w-[224px] object-contain" priority />
          </div>
          <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[.16em] text-brand-700">ログイン</p><h2 className="mt-2 text-3xl font-bold tracking-tight text-ink">アカウントにログイン</h2><p className="mt-2 text-sm text-muted">業務に利用するログイン情報を入力してください。</p></div>
          {params.get("expired") && <div role="status" className="mb-5 rounded-lg border border-amber-200 bg-amber-50 px-3 py-2.5 text-sm text-amber-800">セッションの有効期限が切れました。再度ログインしてください。</div>}
          {mutation.isError && <div role="alert" className="mb-5 rounded-lg border border-red-200 bg-red-50 px-3 py-2.5 text-sm text-red-700">{getErrorMessage(mutation.error)}</div>}
          <form className="space-y-5" onSubmit={form.handleSubmit((values) => mutation.mutate(values))}>
            <label className="field">ユーザー名<input type="text" autoComplete="username" placeholder="ユーザー名を入力" {...form.register("username")} />{form.formState.errors.username && <span className="text-xs text-red-600">{form.formState.errors.username.message}</span>}</label>
            <label className="field">パスワード<div className="relative"><input className="pr-11" type={showPassword ? "text" : "password"} autoComplete="current-password" placeholder="パスワードを入力" {...form.register("password")} /><button type="button" className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink" onClick={() => setShowPassword((value) => !value)} aria-label={showPassword ? "パスワードを隠す" : "パスワードを表示"}>{showPassword ? <EyeOff size={17} /> : <Eye size={17} />}</button></div>{form.formState.errors.password && <span className="text-xs text-red-600">{form.formState.errors.password.message}</span>}</label>
            <Button className="w-full" type="submit" disabled={mutation.isPending}>{mutation.isPending ? <><LockKeyhole size={16} className="animate-pulse" />ログイン中...</> : <>ログイン<MoveRight size={16} /></>}</Button>
          </form>
          <p className="mt-8 text-center text-xs text-slate-400">アカウントが必要な場合は管理者にお問い合わせください。</p>
        </div>
      </section>
    </main>
  );
}