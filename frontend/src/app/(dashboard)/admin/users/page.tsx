"use client";

import { useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Trash2 } from "lucide-react";
import { adminApi } from "@/features/admin/admin.api";
import { PageHeader } from "@/components/ui/page-header";
import { Card } from "@/components/ui/card";
import { FormInput, FormSelect } from "@/components/ui/form-field";
import { Button } from "@/components/ui/button";
import { LoadingState, ErrorState } from "@/components/ui/feedback";
import { formatDate } from "@/lib/utils";

export default function AdminUsersPage() {
  const queryClient = useQueryClient();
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
  const create = useMutation({
    mutationFn: () => adminApi.createUser({
      fullName: newName,
      email: newEmail,
      username: newUsername || undefined,
      password: newPassword,
      organizationId: Number(newOrganizationId),
      roles: [newRole],
    }),
    onSuccess: async () => {
      setNewName("");
      setNewEmail("");
      setNewUsername("");
      setNewPassword("");
      setNewOrganizationId("");
      await queryClient.invalidateQueries({ queryKey: ["admin-users"] });
    },
  });
  const update = useMutation({
    mutationFn: ({ id, accountStatus }: { id: number; accountStatus: "ACTIVE" | "INACTIVE" | "LOCKED" }) =>
      adminApi.updateUser(id, { accountStatus }),
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: ["admin-users"] }),
  });
  const remove = useMutation({
    mutationFn: (id: number) => adminApi.deleteUser(id),
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: ["admin-users"] }),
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
          <FormInput label="Email" type="email" value={newEmail} onChange={(event) => setNewEmail(event.target.value)} />
          <FormInput label="Username" value={newUsername} onChange={(event) => setNewUsername(event.target.value)} />
          <FormInput label="初期パスワード" type="password" value={newPassword} onChange={(event) => setNewPassword(event.target.value)} />
          <FormSelect label="企業" value={newOrganizationId} onChange={(event) => setNewOrganizationId(event.target.value)}>
            <option value="">企業を選択</option>
            {organizations.data?.map((organization) => <option key={organization.id} value={organization.id}>{organization.name}</option>)}
          </FormSelect>
          <FormSelect label="役割" value={newRole} onChange={(event) => setNewRole(event.target.value)}>
            {["CUSTOMER", "STAFF", "ADMIN"].map((item) => <option key={item}>{item}</option>)}
          </FormSelect>
        </div>
        <Button className="mt-3" disabled={!newName || !newEmail || newPassword.length < 12 || !newOrganizationId || create.isPending} onClick={() => create.mutate()}>
          アカウントを作成
        </Button>
      </Card>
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
            {["ACTIVE", "INACTIVE", "LOCKED"].map((item) => <option key={item}>{item}</option>)}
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
                  <td>{user.accountStatus}</td>
                  <td>{formatDate(user.createdAt)}</td>
                  <td>
                    <div className="flex items-center gap-2">
                      <FormSelect label="" value={user.accountStatus} onChange={(event) => update.mutate({ id: user.id, accountStatus: event.target.value as "ACTIVE" | "INACTIVE" | "LOCKED" })}>
                        <option value="ACTIVE">有効</option>
                        <option value="INACTIVE">無効</option>
                        <option value="LOCKED">ロック</option>
                      </FormSelect>
                      <Button size="icon" variant="ghost" aria-label="削除" disabled={remove.isPending} onClick={() => {
                        if (window.confirm("このアカウントを削除しますか？")) remove.mutate(user.id);
                      }}>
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
    </>
  );
}
