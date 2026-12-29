"use client";

import { Suspense, useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Card } from "@/components/ui/card";
import { PageHeader } from "@/components/ui/page-header";
import { FormSelect } from "@/components/ui/form-field";
import { StatusBadge } from "@/components/ui/badge";
import { EmptyState, ErrorState, LoadingState } from "@/components/ui/feedback";
import { workRequestsApi } from "@/features/work-requests/work-requests.api";
import {
  buildWorkRequestActivityFeed,
  sumWorkRequestActivityHours,
} from "@/features/work-requests/work-request-activity";
import { displayWorkRequestStatus } from "@/features/work-requests/work-request-status";
import { formatDateTime, formatHours } from "@/lib/utils";
import { useAuthStore } from "@/stores/auth-store";
import { toast } from "sonner";

function StatisticsContent() {
  const roles = useAuthStore((state) => state.roles);
  const isCustomer = roles.includes("CUSTOMER");
  const queryClient = useQueryClient();
  const currentJapanDate = new Date(
    new Date().toLocaleString("en-US", { timeZone: "Asia/Tokyo" }),
  );
  const [year, setYear] = useState(currentJapanDate.getFullYear());
  const [month, setMonth] = useState<number | "">(currentJapanDate.getMonth() + 1);
  const [selectedRequestId, setSelectedRequestId] = useState<number | null>(null);
  const isCompany = roles.includes("STAFF") || roles.includes("ADMIN");
  const statistics = useQuery({
    queryKey: ["work-request-statistics", year, month],
    queryFn: () => workRequestsApi.statistics(year, month === "" ? undefined : month),
  });
  const requests = useQuery({
    queryKey: ["statistics-work-requests", year, month],
    queryFn: () => workRequestsApi.list({ year: year || undefined, month: month === "" ? undefined : month }),
  });
  const history = useQuery({
    queryKey: ["work-request", selectedRequestId, "history"],
    queryFn: () => workRequestsApi.history(selectedRequestId!),
    enabled: selectedRequestId !== null,
  });
  const events = useQuery({
    queryKey: ["work-request", selectedRequestId, "events"],
    queryFn: () => workRequestsApi.events(selectedRequestId!),
    enabled: selectedRequestId !== null,
  });
  const activityFeed = useMemo(
    () => buildWorkRequestActivityFeed(selectedRequestId, history.data, events.data, isCompany),
    [selectedRequestId, history.data, events.data, isCompany],
  );
  const activityTotals = useMemo(
    () => sumWorkRequestActivityHours(activityFeed),
    [activityFeed],
  );
  const actualTime = useMemo(
    () => statistics.data?.actualTime ?? 0,
    [statistics.data],
  );
  const remainingTime = (statistics.data?.standardTime ?? 0) - actualTime;
  const selectedRequest = requests.data?.find((request) => request.id === selectedRequestId);
  const quantityMutation = useMutation({
    mutationFn: (quantity: number) => workRequestsApi.updateMonthlyQuantity(year, month as number, quantity),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["work-request-statistics"] });
      toast.success("月別数量を保存しました");
    },
    onError: () => toast.error("数量を保存できませんでした"),
  });

  return (
    <div className="pb-24">
      <PageHeader title="" description="" />
      <Card className="statistics-summary mb-5 ml-auto w-full max-w-[760px] border-orange-200 !bg-orange-50 p-4">
        <div className="grid grid-cols-2 gap-3">
          <div className="flex flex-col justify-between gap-3">
            <FormSelect
              className="h-16 min-w-0 rounded-xl border border-orange-100 bg-white/80 px-3 py-2 text-xs [&>select]:h-9 [&>select]:px-2 [&>select]:py-1 [&>select]:text-xs"
              label="年"
              value={String(year)}
              onChange={(event) => {
                setSelectedRequestId(null);
                setYear(Number(event.target.value));
              }}
            >
              {[2023, 2024, 2025, 2026, 2027, 2028].map((item) => (
                <option key={item} value={item}>{item}</option>
              ))}
            </FormSelect>
            <FormSelect
              className="h-16 min-w-0 rounded-xl border border-orange-100 bg-white/80 px-3 py-2 text-xs [&>select]:h-9 [&>select]:px-2 [&>select]:py-1 [&>select]:text-xs"
              label="月"
              value={month === "" ? "" : String(month)}
              onChange={(event) => {
                setSelectedRequestId(null);
                setMonth(event.target.value ? Number(event.target.value) : "");
              }}
            >
              <option value="">全期間</option>
              {Array.from({ length: 12 }, (_, index) => index + 1).map((item) => (
                <option key={item} value={item}>{item}月</option>
              ))}
            </FormSelect>
            <div className="flex h-16 items-center justify-between gap-2 rounded-xl border border-orange-100 bg-white/80 px-3 py-2">
              <div className="flex min-w-0 items-center gap-2">
                <p className="text-xs font-semibold text-muted">数量</p>
                <p className="text-xl font-bold text-ink">
                  {statistics.data?.quantity ?? (statistics.isPending ? "…" : 0)}
                </p>
              </div>
              {isCustomer && month !== "" && (
                <div className="flex items-center">
                  <button
                    type="button"
                    aria-label="数量を減らす"
                    className="h-8 w-8 rounded-l-lg border border-line bg-white text-lg font-bold"
                    disabled={quantityMutation.isPending || (statistics.data?.quantity ?? 0) <= 0}
                    onClick={() => quantityMutation.mutate(Math.max(0, (statistics.data?.quantity ?? 0) - 1))}
                  >
                    −
                  </button>
                  <button
                    type="button"
                    aria-label="数量を増やす"
                    className="h-8 w-8 rounded-r-lg border border-line bg-white text-lg font-bold"
                    disabled={quantityMutation.isPending || statistics.isPending}
                    onClick={() => quantityMutation.mutate((statistics.data?.quantity ?? 0) + 1)}
                  >
                    +
                  </button>
                </div>
              )}
            </div>
          </div>
          {statistics.isPending || requests.isPending ? (
            <div className="flex items-center justify-center rounded-xl border border-orange-100 bg-white/80 p-3">
              <LoadingState label="統計情報を読み込み中" />
            </div>
          ) : statistics.isError || requests.isError ? (
            <div className="rounded-xl border border-orange-100 bg-white/80 p-3">
              <ErrorState
                error={statistics.error ?? requests.error}
                onRetry={() => {
                  void statistics.refetch();
                  void requests.refetch();
                }}
              />
            </div>
          ) : (
            <div className="flex flex-col justify-between gap-3">
              <div className="flex h-16 items-center justify-between gap-2 rounded-xl border border-orange-100 bg-white/80 px-3 py-2">
                <p className="text-xs font-semibold text-muted">実時間</p>
                <p className="text-xl font-bold text-ink">{actualTime} <span className="text-sm">時間</span></p>
              </div>
              <div className="flex h-16 items-center justify-between gap-2 rounded-xl border border-orange-100 bg-white/80 px-3 py-2">
                <p className="text-xs font-semibold text-muted">残り時間</p>
                <p className={`text-xl font-bold ${remainingTime < 0 ? "text-red-700" : "text-emerald-700"}`}>{remainingTime} <span className="text-sm">時間</span></p>
              </div>
              <div className="flex h-16 items-center justify-between gap-2 rounded-xl border border-orange-100 bg-white/80 px-3 py-2">
                <p className="text-xs font-semibold text-muted">時間</p>
                <p className="text-xl font-bold text-ink">{statistics.data?.standardTime ?? 0} <span className="text-sm">時間</span></p>
              </div>
            </div>
          )}
        </div>
      </Card>

      <Card>
        
        {requests.isPending ? (
          <LoadingState label="一覧を読み込み中" />
        ) : requests.isError ? (
          <ErrorState error={requests.error} onRetry={() => void requests.refetch()} />
        ) : requests.data?.length ? (
          <div className="work-request-table-wrap table-wrap">
            <table className="work-request-table">
              <thead><tr>
                <th>番号</th><th>依頼日</th><th>案件管理番号</th><th>部署</th><th>担当者</th><th>案件名</th><th>作業内容</th><th>ファイル</th><th>納品予定日</th><th>備考</th><th>進捗状況</th><th>会社入力日</th><th>JP</th><th>OP</th><th>予定時間</th><th>実績時間</th>
              </tr></thead>
              <tbody>
                {requests.data.map((request, index) => (
                  <tr
                    key={request.id}
                    onClick={() => setSelectedRequestId((current) => current === request.id ? null : request.id)}
                    className={`cursor-pointer ${selectedRequestId === request.id ? "work-request-row-selected" : ""}`}
                  >
                    <td>{index + 1}</td>
                    <td>{formatDateTime(request.createdAt ?? request.enteredAt)}</td>
                    <td>{request.projectManagementNumber ?? request.requestCode ?? "—"}</td>
                    <td>{request.businessDivisionName ?? request.department ?? "—"}</td>
                    <td>{isCustomer ? (request.requestedByUsername ?? "—") : (request.departmentContactPerson ?? "—")}</td>
                    <td>{request.projectName ?? request.title}</td>
                    <td>{request.workContent ?? request.description}</td>
                    <td>{request.fileType ?? request.deliveryFormat ?? "—"}</td>
                    <td>{formatDateTime(request.desiredDeliveryDatetime ?? request.desiredDeliveryDate ?? request.deadline)}</td>
                    <td>{request.remarks ?? "—"}</td>
                    <td><StatusBadge status={(request.progressStatus as typeof request.status) ?? request.status} /></td>
                    <td>{formatDateTime(request.companyInputDate)}</td>
                    <td>{request.jp ?? "—"}</td>
                    <td>{request.op ?? "—"}</td>
                    <td>{formatHours(request.estimatedHours)}</td>
                    <td>{formatHours(request.actualWorkHours ?? request.confirmedHours)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EmptyState title="該当する作業依頼がありません" description="" />
        )}
      </Card>
      {selectedRequestId !== null && (
        <Card className="mt-5 ml-auto w-[70%]">
          {history.isPending || events.isPending ? (
            <LoadingState label="更新履歴を読み込み中" />
          ) : history.isError || events.isError ? (
            <ErrorState
              error={history.error ?? events.error}
              onRetry={() => {
                void history.refetch();
                void events.refetch();
              }}
            />
          ) : activityFeed.length ? (
            <div className="table-wrap">
              <div className="history-panel min-w-[960px]">
                <div className="history-total" aria-label="作業時間の合計">
                  <span>合計</span>
                  <span>{formatHours(activityTotals.estimated)}</span>
                  <span>{formatHours(activityTotals.actual)}</span>
                </div>
                <div className="max-h-[520px] overflow-y-auto">
                  <table className="history-table">
                    <colgroup>
                      <col style={{ width: "14%" }} />
                      <col style={{ width: "12%" }} />
                      <col style={{ width: "16%" }} />
                      <col style={{ width: "14%" }} />
                      <col style={{ width: "10%" }} />
                      <col style={{ width: "10%" }} />
                      <col style={{ width: "12%" }} />
                      <col style={{ width: "12%" }} />
                    </colgroup>
                    <thead>
                      <tr>
                        <th>入力日</th>
                        <th>担当者</th>
                        <th>納品希望日</th>
                        <th>進捗状況</th>
                        <th>JP</th>
                        <th>OP</th>
                        <th>推定時間</th>
                        <th>実際の作業時間</th>
                      </tr>
                    </thead>
                    <tbody>
                      {activityFeed.map((activity) => (
                        <tr key={activity.id}>
                          <td>{activity.inputDate ? formatDateTime(activity.inputDate) : "—"}</td>
                          <td>{activity.assignee}</td>
                          <td>{activity.desiredDeliveryDate ? formatDateTime(activity.desiredDeliveryDate) : "—"}</td>
                          <td>{activity.status ? displayWorkRequestStatus(activity.status) : "—"}</td>
                          <td>{activity.jp ?? "—"}</td>
                          <td>{activity.op ?? "—"}</td>
                          <td>{activity.estimated != null ? formatHours(activity.estimated) : "—"}</td>
                          <td>{activity.actual != null ? formatHours(activity.actual) : "—"}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          ) : (
            <EmptyState title="更新履歴がありません" description="" />
          )}
        </Card>
      )}
    </div>
  );
}

export default function StatisticsPage() {
  return (
    <Suspense fallback={<LoadingState label="統計を読み込み中" />}>
      <StatisticsContent />
    </Suspense>
  );
}
