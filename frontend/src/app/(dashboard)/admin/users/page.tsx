"use client";

import { useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Eye, EyeOff, Trash2 } from "lucide-react";
import { adminApi } from "@/features/admin/admin.api";
import { PageHeader } from "@/components/ui/page-header";
import { Card } from "@/components/ui/card";
import { FormInput, FormSelect } from "@/components/ui/form-field";
import { Button } from "@/components/ui/button";
import { LoadingState, ErrorState } from "@/components/ui/feedback";
import { formatDate } from "@/lib/utils";
import { getErrorMessage } from "@/lib/api/client";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";

export default function AdminUsersPage() {
  const queryClient = useQueryClient();
  const accountStatusLabels: Record<"ACTIVE" | "INACTIVE" | "LOCKED", string> = {
    ACTIVE: "有効",
    INACTIVE: "無効",
    LOCKED: "ロック",
  };
  const users = useQuery({ queryKey: ["admin-users"], queryFn: adminApi.users });
  const organizations = useQuery({ queryKey: ["admin-organizations"], queryFn: adminApi.organizations });
  const [search, setSearch] = useState("");
  const [organizationId, setOrganizationId] = useState("");
  const [role, setRole] = useState("");
  const [status, setStatus] = useState("");
  const [newName, setNewName] = useState("");
  const [newEmail, setNewEmail] = useState("");
  const [newUsername, setNewUsername] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [newOrganizationId, setNewOrganizationId] = useState("");
  const [newRole, setNewRole] = useState("CUSTOMER");
  const [showPassword, setShowPassword] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState<{ id: number; name: string } | null>(null);
  const trimmedEmail = newEmail.trim();
  const emailIsValid = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmedEmail);
  const createIsReady =
    newName.trim().length > 0 &&
    emailIsValid &&
    newPassword.length >= 12 &&
    (newRole === "ADMIN" || newOrganizationId !== "");
  const create = useMutation({
    mutationFn: () => adminApi.createUser({
      fullName: newName.trim(),
      email: trimmedEmail,
      username: newUsername.trim() || undefined,
      password: newPassword,
      organizationId: newOrganizationId ? Number(newOrganizationId) : undefined,
      roles: [newRole],
    }),
    onSuccess: async () => {
      setNewName("");
      setNewEmail("");
      setNewUsername("");
      setNewPassword("");
      setNewOrganizationId("");
      await queryClient.invalidateQueries({ queryKey: ["admin-users"] });
      toast.success("アカウントを作成しました");
    },
    onError: (error) => toast.error(getErrorMessage(error)),
  });
  const update = useMutation({
    mutationFn: ({ id, accountStatus }: { id: number; accountStatus: "ACTIVE" | "INACTIVE" | "LOCKED" }) =>
      adminApi.updateUser(id, { accountStatus }),
    onSuccess: async (_response, variables) => {
      await queryClient.invalidateQueries({ queryKey: ["admin-users"] });
      toast.success(
        variables.accountStatus === "ACTIVE"
          ? "アカウントを有効にしました"
          : variables.accountStatus === "LOCKED"
            ? "アカウントをロックしました"
            : "アカウントを無効にしました",
      );
    },
    onError: (error) => toast.error(getErrorMessage(error)),
  });
  const remove = useMutation({
    mutationFn: (id: number) => adminApi.deleteUser(id),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["admin-users"] });
      toast.success("アカウントを削除しました");
    },
    onError: (error) => toast.error(getErrorMessage(error)),
  });
  const filtered = useMemo(() => (users.data ?? []).filter((user) =>
    (!search || `${user.fullName} ${user.email} ${user.username}`.toLowerCase().includes(search.toLowerCase()))
    && (!organizationId || String(user.organizationId ?? "") === organizationId)
    && (!role || user.roles.includes(role))
    && (!status || user.accountStatus === status)
  ), [organizationId, role, search, status, users.data]);

  if (users.isPending || organizations.isPending) return <LoadingState label="ユーザーを読み込み中" />;
  if (users.isError || organizations.isError) return <ErrorState error={users.error ?? organizations.error} onRetry={() => void users.refetch()} />;

  return (
    <>
      <PageHeader title="ユーザー管理" description="全アカウントの確認・状態変更" />
      <Card className="mb-4 p-4">
        <div className="grid gap-3 md:grid-cols-6">
          <FormInput label="氏名" value={newName} onChange={(event) => setNewName(event.target.value)} />
          <FormInput
            label="Email"
            type="email"
            required
            value={newEmail}
            onChange={(event) => setNewEmail(event.target.value)}
            error={newEmail && !emailIsValid ? "Emailの形式が正しくありません" : undefined}
          />
          <FormInput label="Username" value={newUsername} onChange={(event) => setNewUsername(event.target.value)} />
          <label className="field">
            <span className="field-label">初期パスワード</span>
            <div className="relative">
              <input
                className="pr-11"
                type={showPassword ? "text" : "password"}
                value={newPassword}
                minLength={12}
                onChange={(event) => setNewPassword(event.target.value)}
                required
              />
              <button
                type="button"
                className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-ink"
                onClick={() => setShowPassword((value) => !value)}
                aria-label={showPassword ? "パスワードを隠す" : "パスワードを表示"}
              >
                {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
            </div>
          </label>
          <FormSelect label="企業" value={newOrganizationId} onChange={(event) => setNewOrganizationId(event.target.value)}>
            <option value="">{newRole === "ADMIN" ? "不要（管理者）" : "企業を選択"}</option>
            {organizations.data?.map((organization) => <option key={organization.id} value={organization.id}>{organization.name}</option>)}
          </FormSelect>
          <FormSelect label="役割" value={newRole} onChange={(event) => setNewRole(event.target.value)}>
            {["CUSTOMER", "STAFF", "ADMIN"].map((item) => <option key={item}>{item}</option>)}
          </FormSelect>
        </div>
        <Button
          className="mt-3"
          disabled={
            !createIsReady ||
            create.isPending
          }
          onClick={() => create.mutate()}
        >
          アカウントを作成
        </Button>
      </Card>
      <ConfirmDialog
        open={deleteTarget !== null}
        title="アカウントを削除しますか？"
        description={deleteTarget ? `${deleteTarget.name} のアカウントを削除します。` : ""}
        pending={remove.isPending}
        onOpenChange={(open) => {
          if (!open) setDeleteTarget(null);
        }}
        onConfirm={() => {
          if (deleteTarget) {
            remove.mutate(deleteTarget.id, {
              onSuccess: () => setDeleteTarget(null),
            });
          }
        }}
      />
      <Card className="mb-4 p-4">
        <div className="grid gap-3 md:grid-cols-4">
          <FormInput label="検索" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="名前・メール・ユーザー名" />
          <FormSelect label="企業" value={organizationId} onChange={(event) => setOrganizationId(event.target.value)}>
            <option value="">全企業</option>
            {organizations.data?.map((organization) => <option key={organization.id} value={organization.id}>{organization.name}</option>)}
          </FormSelect>
          <FormSelect label="役割" value={role} onChange={(event) => setRole(event.target.value)}>
            <option value="">全役割</option>
            {["ADMIN", "CUSTOMER", "STAFF"].map((item) => <option key={item}>{item}</option>)}
          </FormSelect>
          <FormSelect label="状態" value={status} onChange={(event) => setStatus(event.target.value)}>
            <option value="">全状態</option>
            {(["ACTIVE", "INACTIVE", "LOCKED"] as const).map((item) => (
              <option key={item} value={item}>{accountStatusLabels[item]}</option>
            ))}
          </FormSelect>
        </div>
      </Card>
      <Card>
        <div className="table-wrap">
          <table>
            <thead><tr><th>名前</th><th>Email / Username</th><th>企業</th><th>役割</th><th>状態</th><th>作成日</th><th>操作</th></tr></thead>
            <tbody>
              {filtered.map((user) => (
                <tr key={user.id}>
                  <td>{user.fullName}</td>
                  <td>{user.email}<br /><span className="text-xs text-muted">{user.username}</span></td>
                  <td>{organizations.data?.find((item) => item.id === user.organizationId)?.name ?? "—"}</td>
                  <td>{user.roles.join(", ")}</td>
                  <td>{accountStatusLabels[user.accountStatus as "ACTIVE" | "INACTIVE" | "LOCKED"] ?? user.accountStatus}</td>
                  <td>{formatDate(user.createdAt)}</td>
                  <td>
                    <div className="flex items-center gap-2">
                      <FormSelect label="" value={user.accountStatus} onChange={(event) => update.mutate({ id: user.id, accountStatus: event.target.value as "ACTIVE" | "INACTIVE" | "LOCKED" })}>
                        <option value="ACTIVE">有効</option>
                        <option value="INACTIVE">無効</option>
                        <option value="LOCKED">ロック</option>
                      </FormSelect>
                      <Button size="icon" variant="ghost" aria-label="削除" disabled={remove.isPending} onClick={() => setDeleteTarget({ id: user.id, name: user.fullName })}>
                        <Trash2 size={15} />
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>
      <ConfirmDialog
        open={deleteTarget !== null}
        title="アカウントを削除しますか？"
        description={deleteTarget ? `${deleteTarget.name} のアカウントを削除します。` : ""}
        pending={remove.isPending}
        onOpenChange={(open) => {
          if (!open) setDeleteTarget(null);
        }}
        onConfirm={() => {
          if (deleteTarget) {
            remove.mutate(deleteTarget.id, {
              onSuccess: () => setDeleteTarget(null),
            });
          }
        }}
      />
    </>
  );
}
