"use client";

import { useState } from "react";
import { Eye, EyeOff, KeyRound } from "lucide-react";
import { useAuthStore } from "@/stores/auth-store";
import { PageHeader } from "@/components/ui/page-header";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { changePassword } from "@/features/auth/auth.api";
import { toast } from "sonner";

export default function SettingsPage() {
  const roles = useAuthStore((state) => state.roles);
  const isCustomer = roles.includes("CUSTOMER");
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [pending, setPending] = useState(false);
  const [showCurrentPassword, setShowCurrentPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  const submitPasswordChange = async () => {
    if (newPassword.length < 12) {
      toast.error("新しいパスワードは12文字以上で入力してください");
      return;
    }
    if (newPassword !== confirmPassword) {
      toast.error("確認用パスワードが一致しません");
      return;
    }
    setPending(true);
    try {
      await changePassword(currentPassword, newPassword);
      setCurrentPassword("");
      setNewPassword("");
      setConfirmPassword("");
      toast.success("パスワードを変更しました");
    } catch {
      toast.error("現在のパスワードまたは入力内容をご確認ください");
    } finally {
      setPending(false);
    }
  };

  if (roles.includes("STAFF") || roles.includes("ADMIN")) {
    return <PageHeader title="設定" description="利用できる設定項目がありません。" />;
  }

  if (!isCustomer) {
    return (
      <>
        <PageHeader title="設定" description="アカウント設定" />
      </>
    );
  }

  return (
    <>
      <PageHeader title="設定" description="パスワードを変更します。" />
      <Card className="max-w-xl">
        <CardHeader>
          <CardTitle>パスワード変更</CardTitle>
          <KeyRound className="text-brand-700" size={18} />
        </CardHeader>
        <CardContent className="space-y-4">
          <label className="field">
            <span className="field-label">現在のパスワード</span>
            <div className="relative">
              <input className="pr-11" type={showCurrentPassword ? "text" : "password"} required value={currentPassword} onChange={(event) => setCurrentPassword(event.target.value)} />
              <button type="button" className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink" onClick={() => setShowCurrentPassword((value) => !value)} aria-label={showCurrentPassword ? "現在のパスワードを隠す" : "現在のパスワードを表示"}>
                {showCurrentPassword ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
            </div>
          </label>
          <label className="field">
            <span className="field-label">新しいパスワード</span>
            <div className="relative">
              <input className="pr-11" type={showNewPassword ? "text" : "password"} required minLength={12} value={newPassword} onChange={(event) => setNewPassword(event.target.value)} />
              <button type="button" className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink" onClick={() => setShowNewPassword((value) => !value)} aria-label={showNewPassword ? "新しいパスワードを隠す" : "新しいパスワードを表示"}>
                {showNewPassword ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
            </div>
          </label>
          <label className="field">
            <span className="field-label">新しいパスワード（確認）</span>
            <div className="relative">
              <input className="pr-11" type={showConfirmPassword ? "text" : "password"} required minLength={12} value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} />
              <button type="button" className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink" onClick={() => setShowConfirmPassword((value) => !value)} aria-label={showConfirmPassword ? "確認用パスワードを隠す" : "確認用パスワードを表示"}>
                {showConfirmPassword ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
            </div>
          </label>
          <Button
            disabled={pending || !currentPassword || !newPassword || !confirmPassword}
            onClick={submitPasswordChange}
          >
            {pending ? "変更中..." : "パスワードを変更"}
          </Button>
        </CardContent>
      </Card>
    </>
  );
}