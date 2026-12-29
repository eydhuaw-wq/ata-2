"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { adminApi } from "@/features/admin/admin.api";
import { PageHeader } from "@/components/ui/page-header";
import { Card } from "@/components/ui/card";
import { FormInput, FormSelect } from "@/components/ui/form-field";
import { Button } from "@/components/ui/button";
import { LoadingState, ErrorState } from "@/components/ui/feedback";
import { toast } from "sonner";
import { formatDate } from "@/lib/utils";
import { getErrorMessage } from "@/lib/api/client";

export default function AdminCompaniesPage() {
  const queryClient = useQueryClient();
  const organizations = useQuery({ queryKey: ["admin-organizations"], queryFn: adminApi.organizations });
  const users = useQuery({ queryKey: ["admin-users"], queryFn: adminApi.users });
  const [name, setName] = useState("");
  const [companyCode, setCompanyCode] = useState("");
  const [email, setEmail] = useState("");
  const create = useMutation({
    mutationFn: () => adminApi.createOrganization({ name, companyCode, organizationType: "CUSTOMER", email }),
    onSuccess: async () => {
      setName("");
      setCompanyCode("");
      setEmail("");
      await queryClient.invalidateQueries({ queryKey: ["admin-organizations"] });
      toast.success("企業を登録しました");
    },
    onError: (error) => toast.error(getErrorMessage(error)),
  });
  const toggle = useMutation({
    mutationFn: ({ id, active }: { id: number; active: boolean }) => adminApi.setOrganizationActive(id, active),
    onSuccess: async (_response, variables) => {
      await queryClient.invalidateQueries({ queryKey: ["admin-organizations"] });
      toast.success(variables.active ? "企業を有効にしました" : "企業を無効にしました");
    },
    onError: (error) => toast.error(getErrorMessage(error)),
  });

  if (organizations.isPending || users.isPending) return <LoadingState label="企業を読み込み中" />;
  if (organizations.isError || users.isError) return <ErrorState error={organizations.error ?? users.error} onRetry={() => void organizations.refetch()} />;

  return (
    <>
      <PageHeader title="企業管理" description="企業の追加・状態管理" />
      <Card className="mb-4 p-4">
        <div className="grid gap-3 md:grid-cols-4">
          <FormInput label="企業名" value={name} onChange={(event) => setName(event.target.value)} />
          <FormInput label="Company Code" value={companyCode} onChange={(event) => setCompanyCode(event.target.value)} />
          <FormInput label="メール" type="email" value={email} onChange={(event) => setEmail(event.target.value)} />
          <Button className="self-end" disabled={!name.trim() || create.isPending} onClick={() => create.mutate()}>企業を追加</Button>
        </div>
      </Card>
      <Card>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Company Code</th><th>企業名</th><th>Email</th><th>アカウント数</th><th>状態</th><th>作成日</th><th>操作</th></tr></thead>
            <tbody>
              {organizations.data?.map((organization) => (
                <tr key={organization.id}>
                  <td>{organization.companyCode ?? "—"}</td>
                  <td>{organization.name}</td>
                  <td>{organization.email ?? "—"}</td>
                  <td>{users.data?.filter((user) => user.organizationId === organization.id).length ?? 0}</td>
                  <td>{organization.active ? "有効" : "無効"}</td>
                  <td>{formatDate(organization.createdAt)}</td>
                  <td>
                    <Button size="sm" variant="secondary" disabled={toggle.isPending} onClick={() => toggle.mutate({ id: organization.id, active: !organization.active })}>
                      {organization.active ? "無効化" : "有効化"}
                    </Button>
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
