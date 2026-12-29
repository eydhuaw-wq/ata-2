"use client";

import { useState } from "react";
import { KeyRound } from "lucide-react";
import { useAuthStore } from "@/stores/auth-store";
import { PageHeader } from "@/components/ui/page-header";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { FormInput } from "@/components/ui/form-field";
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
          <FormInput
            label="現在のパスワード"
            type="password"
            required
            value={currentPassword}
            onChange={(event) => setCurrentPassword(event.target.value)}
          />
          <FormInput
            label="新しいパスワード"
            type="password"
            required
            minLength={12}
            value={newPassword}
            onChange={(event) => setNewPassword(event.target.value)}
          />
          <FormInput
            label="新しいパスワード（確認）"
            type="password"
            required
            minLength={12}
            value={confirmPassword}
            onChange={(event) => setConfirmPassword(event.target.value)}
          />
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