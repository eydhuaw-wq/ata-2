"use client";

import { useQuery } from "@tanstack/react-query";
import { Building2, ClipboardList, Users, UserRound } from "lucide-react";
import { adminApi } from "@/features/admin/admin.api";
import { Card } from "@/components/ui/card";
import { PageHeader } from "@/components/ui/page-header";
import { LoadingState, ErrorState } from "@/components/ui/feedback";

export default function AdminDashboardPage() {
  const organizations = useQuery({ queryKey: ["admin-organizations"], queryFn: adminApi.organizations });
  const users = useQuery({ queryKey: ["admin-users"], queryFn: adminApi.users });
  const workRequests = useQuery({ queryKey: ["admin-work-requests"], queryFn: adminApi.workRequests });

  if (organizations.isPending || users.isPending || workRequests.isPending) {
    return <LoadingState label="管理統計を読み込み中" />;
  }
  if (organizations.isError || users.isError || workRequests.isError) {
    return <ErrorState error={organizations.error ?? users.error ?? workRequests.error} onRetry={() => {
      void organizations.refetch();
      void users.refetch();
      void workRequests.refetch();
    }} />;
  }

  const customerCount = (users.data ?? []).filter((user) => user.roles.includes("CUSTOMER")).length;
  const employeeCount = (users.data ?? []).filter((user) => user.roles.includes("STAFF")).length;
  const cards = [
    { label: "企業", value: organizations.data?.length ?? 0, icon: Building2 },
    { label: "アカウント", value: users.data?.length ?? 0, icon: Users },
    { label: "Customer", value: customerCount, icon: UserRound },
    { label: "Employee", value: employeeCount, icon: Users },
    { label: "Work Request", value: workRequests.data?.length ?? 0, icon: ClipboardList },
  ];
  return (
    <>
      <PageHeader title="統計情報" description="システム全体の管理統計" />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
        {cards.map(({ label, value, icon: Icon }) => (
          <Card key={label} className="p-5">
            <div className="flex items-center justify-between">
              <p className="text-xs font-semibold text-muted">{label}</p>
              <Icon size={18} className="text-brand-700" />
            </div>
            <p className="mt-3 text-3xl font-bold text-ink">{value}</p>
          </Card>
        ))}
      </div>
    </>
  );
}
