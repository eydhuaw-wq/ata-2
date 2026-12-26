"use client";

import { Suspense, useEffect, useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useSearchParams } from "next/navigation";
import { Check, Clock3, Search, SlidersHorizontal, UserRound, Building2, X } from "lucide-react";
import { workRequestsApi } from "@/features/work-requests/work-requests.api";
import { staffApi } from "@/features/staff/staff.api";
import { PageHeader } from "@/components/ui/page-header";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { StatusBadge } from "@/components/ui/badge";
import { EmptyState, ErrorState, LoadingState } from "@/components/ui/feedback";
import {
  FormInput,
  FormSelect,
  FormTextarea,
} from "@/components/ui/form-field";
import { formatDateTime, formatHistoryDateTime, formatHours, toDateInput, toDateTimeInput } from "@/lib/utils";
import type { RequestStatus, WorkRequest } from "@/types/api";
import { useAuthStore } from "@/stores/auth-store";
import { toast } from "sonner";

const statuses: RequestStatus[] = [
  "SUBMITTED",
  "ACCEPTED",
  "IN_PROGRESS",
  "REVIEWING",
  "DELIVERED",
  "REVISION_REQUESTED",
  "COMPLETED",
  "CANCELLED",
];
const formats = [
  "PDF",
  "MP4",
  "DOCX",
  "XLSX",
  "PPTX",
  "AI",
  "PSD",
  "JPG",
  "PNG",
  "OTHER",
] as const;
const statusLabels: Record<RequestStatus, string> = {
  SUBMITTED: "Đã gửi",
  ACCEPTED: "Đã tiếp nhận",
  IN_PROGRESS: "Đang xử lý",
  REVIEWING: "Đang kiểm tra",
  DELIVERED: "Đã bàn giao",
  REVISION_REQUESTED: "Yêu cầu chỉnh sửa",
  COMPLETED: "Hoàn thành",
  CANCELLED: "Đã hủy",
};

export default function WorkRequestsPage() {
  return (
    <Suspense fallback={<LoadingState label="Đang tải yêu cầu công việc" />}>
      <WorkRequestsContent />
    </Suspense>
  );
}

function WorkRequestsContent() {
  const searchParams = useSearchParams();
  const roles = useAuthStore((state) => state.roles);
  const isCompany =
    roles.includes("COMPANY") ||
    roles.includes("ADMIN") ||
    roles.includes("STAFF");
  const isCustomer = roles.includes("CUSTOMER");
  const queryClient = useQueryClient();
  const [search, setSearch] = useState(searchParams.get("search") ?? "");
  const [status, setStatus] = useState<RequestStatus | "ALL">("ALL");
  const [month, setMonth] = useState<number | "">("");
  const [year, setYear] = useState<number | "">("");
  const [page, setPage] = useState(1);
  const [selectedId, setSelectedId] = useState<number | null>(() => {
    const value = searchParams.get("selectedId");
    return value && Number.isFinite(Number(value)) ? Number(value) : null;
  });
  const [createMode, setCreateMode] = useState(isCustomer && !searchParams.get("selectedId"));
  const [successMessage, setSuccessMessage] = useState("");

  const [requestCode, setRequestCode] = useState("");
  const [formDepartment, setFormDepartment] = useState("");
  const [projectTitle, setProjectTitle] = useState("");
  const [projectDescription, setProjectDescription] = useState("");
  const [deliveryFormat, setDeliveryFormat] =
    useState<(typeof formats)[number]>("OTHER");
  const [deadline, setDeadline] = useState("");
  const [note, setNote] = useState("");
  const [revisionNote, setRevisionNote] = useState("");
  const [quantity, setQuantity] = useState("0");
  const now = new Date();
  const [statsYear, setStatsYear] = useState(now.getFullYear());
  const [statsMonth, setStatsMonth] = useState<number | "">(now.getMonth() + 1);

  const [processingStatus, setProcessingStatus] = useState<RequestStatus | "">(
    "",
  );
  const [estimatedHours, setEstimatedHours] = useState("");
  const [actualHours, setActualHours] = useState("");
  const [processingContent, setProcessingContent] = useState("");
  const [jp, setJp] = useState("");
  const [op, setOp] = useState("");
  const [companyInputDate, setCompanyInputDate] = useState("");

  const query = useQuery({
    queryKey: ["work-requests", { status, search, month, year }],
    queryFn: () =>
      workRequestsApi.list({
        status: status === "ALL" ? undefined : status,
        search: search.trim() || undefined,
        month: month || undefined,
        year: year || undefined,
      }),
  });
  const selected = useQuery({
    queryKey: ["work-request", selectedId],
    queryFn: () => workRequestsApi.get(selectedId!),
    enabled: selectedId !== null,
  });
  const history = useQuery({
    queryKey: ["work-request", selectedId, "history"],
    queryFn: () => workRequestsApi.history(selectedId!),
    enabled: selectedId !== null,
  });
  const events = useQuery({
    queryKey: ["work-request", selectedId, "events"],
    queryFn: () => workRequestsApi.events(selectedId!),
    enabled: selectedId !== null,
  });
  const staff = useQuery({
    queryKey: ["staff"],
    queryFn: staffApi.list,
    enabled: isCompany,
  });
  const statistics = useQuery({
    queryKey: ["work-request-statistics", statsYear, statsMonth],
    queryFn: () => workRequestsApi.statistics(statsYear, statsMonth === "" ? undefined : statsMonth),
  });

  const filtered = useMemo(() => query.data ?? [], [query.data]);
  const selectedRequest = selected.data ?? null;
  useEffect(() => {
    if (!selectedRequest || createMode) return;
    queueMicrotask(() => {
      setRequestCode(selectedRequest.requestCode ?? "");
      setQuantity(String(selectedRequest.quantity ?? 0));
      setFormDepartment(selectedRequest.department ?? "");
      setProjectTitle(selectedRequest.title);
      setProjectDescription(selectedRequest.description);
      setDeliveryFormat(selectedRequest.deliveryFormat ?? "OTHER");
      setDeadline(toDateInput(selectedRequest.deadline));
      setNote(selectedRequest.note ?? "");
      setProcessingStatus(selectedRequest.status);
      setEstimatedHours(selectedRequest.estimatedHours == null ? "" : String(selectedRequest.estimatedHours));
      setActualHours(selectedRequest.confirmedHours == null ? "" : String(selectedRequest.confirmedHours));
      setJp(selectedRequest.jp ?? "");
      setOp(selectedRequest.op ?? "");
      setProcessingContent(selectedRequest.processingContent ?? "");
      setCompanyInputDate(toDateInput(selectedRequest.companyInputDate));
    });
  }, [selectedRequest, createMode]);
  const pageSize = 9;
  const rows = filtered.slice((page - 1) * pageSize, page * pageSize);
  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));

  const clearForm = () => {
    setSelectedId(null);
    setCreateMode(isCustomer);
    setRequestCode("");
    setFormDepartment("");
    setProjectTitle("");
    setProjectDescription("");
    setDeliveryFormat("OTHER");
    setDeadline("");
    setNote("");
    setRevisionNote("");
    setQuantity("0");
    setProcessingStatus("");
    setEstimatedHours("");
    setActualHours("");
    setProcessingContent("");
    setJp("");
    setOp("");
    setCompanyInputDate("");
  };

  const selectRequest = (request: WorkRequest) => {
    setSuccessMessage("");
    setCreateMode(false);
    setSelectedId(request.id);
    setRequestCode(request.requestCode ?? "");
    setFormDepartment(request.department ?? "");
    setProjectTitle(request.title);
    setProjectDescription(request.description);
    setDeliveryFormat(request.deliveryFormat ?? "OTHER");
    setDeadline(
      toDateTimeInput(
        request.desiredDeliveryDatetime ??
        request.desiredDeliveryDate ??
        request.deadline,
      ),
    );
    setNote(request.note ?? "");
    setRevisionNote("");
    setProcessingStatus(request.status);
    setEstimatedHours(
      request.estimatedHours == null ? "" : String(request.estimatedHours),
    );
    setActualHours(
      request.confirmedHours == null ? "" : String(request.confirmedHours),
    );
    setProcessingContent(request.processingContent ?? "");
    setJp(request.jp ?? "");
    setOp(request.op ?? "");
    setCompanyInputDate(toDateInput(request.companyInputDate));
  };

  const beginCreateFromLatest = () => {
    if (!isCustomer || createMode) return;
    const latest = filtered[0];
    setCreateMode(true);
    setRequestCode("");
    setFormDepartment(latest?.department ?? "");
    setDeliveryFormat(latest?.deliveryFormat ?? "OTHER");
    setProjectTitle("");
    setProjectDescription("");
    setDeadline("");
    setNote(latest?.note ?? "");
    setRevisionNote("");
  };

  const customerMutation = useMutation({
    mutationFn: () =>
      selectedId !== null && !createMode
        ? workRequestsApi.update(selectedId, {
            title: projectTitle.trim(),
            description: projectDescription.trim(),
            deadline: deadline || null,
            deadlineDatetime: deadline
              ? new Date(deadline).toISOString()
              : null,
            requestCode: requestCode.trim() || undefined,
            department: formDepartment.trim() || null,
            deliveryFormat,
            note: note.trim() || null,
            quantity: quantity === "" ? 0 : Number(quantity),
            comment: revisionNote.trim() || "Khách hàng cập nhật yêu cầu",
          })
        : workRequestsApi.create({
            title: projectTitle.trim(),
            description: projectDescription.trim(),
            deadline: deadline || null,
            deadlineDatetime: deadline
              ? new Date(deadline).toISOString()
              : null,
            requestCode: null,
            department: formDepartment.trim() || null,
            deliveryFormat,
            note: note.trim() || null,
            quantity: quantity === "" ? 0 : Number(quantity),
          }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["work-requests"] });
      await queryClient.invalidateQueries({ queryKey: ["work-request"] });
      await queryClient.invalidateQueries({ queryKey: ["work-request-statistics"] });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "history"],
      });
      setSuccessMessage(
        selectedId !== null && !createMode
          ? "Cập nhật Work Request thành công."
          : "Gửi Work Request thành công.",
      );
      toast.success(
        selectedId !== null && !createMode
          ? "Work Request updated successfully"
          : "Work Request created successfully",
      );
      clearForm();
    },
    onError: () => toast.error("Please check your input"),
  });

  const processingMutation = useMutation({
    mutationFn: () =>
      workRequestsApi.updateProcessing(selectedId!, {
        estimatedHours: estimatedHours === "" ? null : Number(estimatedHours),
        confirmedHours: actualHours === "" ? null : Number(actualHours),
        jp: jp || null,
        op: op || null,
        processingContent: processingContent || null,
        companyInputDate: companyInputDate || null,
        status: processingStatus || selectedRequest!.status,
      }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["work-requests"] });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId],
      });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "events"],
      });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "status-history"],
      });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "history"],
      });
      setSuccessMessage("Cập nhật xử lý Work Request thành công.");
      toast.success("Progress updated successfully");
    },
    onError: () => toast.error("You do not have permission"),
  });

  const activityFeed = useMemo(() => {
    if (!selectedId) return [];
    const items = new Map<string, {
      id: string;
      actorName: string;
      role: "CUSTOMER" | "COMPANY";
      actionType: string;
      time: string;
      assignee: string;
      jp: string | null;
      op: string | null;
      status: string | null;
      estimated: number | null;
      actual: number | null;
    }>();

    for (const item of history.data ?? []) {
      if (!isCompany && item.actorRole === "CUSTOMER" &&
          (item.actionType === "CREATE" || item.actionType === "UPDATE")) {
        continue;
      }
      const changedFields = item.changedFields ?? {};
      const jpChange = changedFields.jp && typeof changedFields.jp === "object"
        ? (changedFields.jp as { new?: unknown }).new : null;
      const opChange = changedFields.op && typeof changedFields.op === "object"
        ? (changedFields.op as { new?: unknown }).new : null;
      const statusChange =
        (changedFields.progressStatus && typeof changedFields.progressStatus === "object"
          ? (changedFields.progressStatus as { new?: unknown }).new : null) ??
        (changedFields.status && typeof changedFields.status === "object"
          ? (changedFields.status as { new?: unknown }).new : null) ??
        item.progressStatus;
      const estimatedChange =
        changedFields.estimatedHours && typeof changedFields.estimatedHours === "object"
          ? (changedFields.estimatedHours as { new?: unknown }).new
          : null;
      const actualChange =
        (changedFields.actualWorkHours && typeof changedFields.actualWorkHours === "object"
          ? (changedFields.actualWorkHours as { new?: unknown }).new : null) ??
        (changedFields.confirmedHours && typeof changedFields.confirmedHours === "object"
          ? (changedFields.confirmedHours as { new?: unknown }).new : null);
      const estimatedNumber =
        typeof estimatedChange === "number" ? estimatedChange :
        typeof estimatedChange === "string" && estimatedChange.trim() ? Number(estimatedChange) :
        item.estimatedHours;
      const actualNumber =
        typeof actualChange === "number" ? actualChange :
        typeof actualChange === "string" && actualChange.trim() ? Number(actualChange) :
        item.actualWorkHours;
      items.set(`history-${item.id}`, {
        id: `history-${item.id}`,
        actorName: item.actorName ?? "Hệ thống",
        role: item.actorRole,
        actionType: item.actionType,
        time: item.createdAt,
        assignee: item.assigneeName ?? item.actorName ?? "Chưa phân công",
        jp: jpChange == null ? null : String(jpChange),
        op: opChange == null ? null : String(opChange),
        status: statusChange == null ? null : String(statusChange),
        estimated: estimatedNumber,
        actual: actualNumber,
      });
    }

    for (const event of events.data ?? []) {
      if (!["CREATED", "REVISION_UPDATED", "PROCESSING_UPDATED", "ACCEPTED", "REVISION_REQUESTED"].includes(event.eventType)) continue;
      const role = event.actorRole === "CUSTOMER" ? "CUSTOMER" : "COMPANY";
      if (!isCompany && role === "CUSTOMER" &&
          (event.eventType === "CREATED" || event.eventType === "REVISION_UPDATED")) {
        continue;
      }
      const duplicate = Array.from(items.values()).some((item) =>
        item.actorName === (event.actorName ?? "Hệ thống") &&
        item.role === role &&
        Math.abs(new Date(item.time).getTime() - new Date(event.createdAt).getTime()) < 2000,
      );
      if (duplicate) continue;
      const payload = event.payload ?? {};
      const nested = (value: unknown) => value && typeof value === "object" && "new" in value
        ? (value as { new?: unknown }).new : value;
      const changes =
        payload.changes && typeof payload.changes === "object"
          ? payload.changes as Record<string, unknown>
          : {};
      const estimated = nested(
        payload.estimatedHoursTotal ??
        payload.estimatedHours ??
        changes.estimatedHours,
      );
      const actual = nested(
        payload.confirmedHoursTotal ??
        payload.confirmedHours ??
        changes.confirmedHours ??
        changes.actualWorkHours,
      );
      const jp = nested(payload.responsibleJp ?? payload.jp ?? changes.jp);
      const op = nested(payload.responsibleOp ?? payload.op ?? changes.op);
      const status = nested(
        payload.statusAfter ??
        payload.newStatus ??
        changes.progressStatus ??
        changes.status,
      );
      items.set(`event-${event.id}`, {
        id: `event-${event.id}`,
        actorName: event.actorName ?? "Hệ thống",
        role,
        actionType: event.eventType === "CREATED" ? "CREATE" :
          event.eventType === "REVISION_UPDATED" ? "UPDATE" :
          event.eventType === "PROCESSING_UPDATED" ? "PROCESS_UPDATE" : "STATUS_UPDATE",
        time: event.createdAt,
        assignee: event.actorName ?? "Chưa phân công",
        jp: jp == null ? null : String(jp),
        op: op == null ? null : String(op),
        status: status == null ? null : String(status),
        estimated: typeof estimated === "number" ? estimated :
          typeof estimated === "string" && estimated.trim() ? Number(estimated) : null,
        actual: typeof actual === "number" ? actual :
          typeof actual === "string" && actual.trim() ? Number(actual) : null,
      });
    }

    return Array.from(items.values()).sort((a, b) =>
      new Date(b.time).getTime() - new Date(a.time).getTime());
  }, [selectedId, history.data, events.data, isCompany]);

  const clearFilters = () => {
    setSearch("");
    setStatus("ALL");
    setMonth("");
    setYear("");
    setPage(1);
  };

  return (
    <>
      <PageHeader
        title={isCompany ? "Quản lý yêu cầu công việc" : "Yêu cầu công việc"}
        description="Danh sách, nhập liệu và lịch sử trên cùng một trang."
      />
      <Card className="mb-5">
        <div className="flex flex-col gap-4 p-4 md:flex-row md:items-center md:justify-between">
          <div className="flex flex-wrap items-end gap-3">
            <FormSelect label="年" aria-label="Năm thống kê" value={String(statsYear)} onChange={(event) => setStatsYear(Number(event.target.value))} className="w-[110px]">
              {Array.from({ length: 6 }, (_, i) => statsYear - 3 + i).map((year) => (
                <option key={year} value={year}>{year}</option>
              ))}
            </FormSelect>
            <FormSelect label="月" aria-label="Tháng thống kê" value={statsMonth === "" ? "" : String(statsMonth)} onChange={(event) => setStatsMonth(event.target.value ? Number(event.target.value) : "")} className="w-[110px]">
              <option value="">Cả năm</option>
              {Array.from({ length: 12 }, (_, i) => i + 1).map((month) => (
                <option key={month} value={month}>{month}月</option>
              ))}
            </FormSelect>
          </div>
          {statistics.isPending ? (
            <p className="text-sm text-muted">Đang tải thống kê…</p>
          ) : statistics.isError ? (
            <p className="text-sm text-red-600">Không thể tải thống kê.</p>
          ) : (
            <div className="grid flex-1 grid-cols-2 gap-3 md:max-w-[760px] md:grid-cols-4">
              {[
                ["数量", statistics.data?.quantity ?? 0, "text-ink", ""],
                ["実時間", statistics.data?.actualTime ?? 0, "text-blue-700", "h"],
                ["時間", statistics.data?.standardTime ?? 0, "text-slate-700", "h"],
                ["過不足", statistics.data?.difference ?? 0, (statistics.data?.difference ?? 0) > 0 ? "text-red-600" : (statistics.data?.difference ?? 0) < 0 ? "text-emerald-600" : "text-slate-700", "h"],
              ].map(([label, value, color, unit]) => (
                <div key={String(label)} className="rounded-xl border border-line bg-slate-50/70 px-4 py-3">
                  <p className="text-[11px] font-bold text-muted">{label}</p>
                  <p className={`mt-1 text-xl font-bold ${color}`}>
                    {String(label) === "過不足" && Number(value) > 0 ? "+" : ""}{value}{unit}
                  </p>
                </div>
              ))}
            </div>
          )}
        </div>
      </Card>
      {successMessage && (
        <div
          role="status"
          className="mb-5 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-700"
        >
          {successMessage}
        </div>
      )}

      <Card className="mb-5">
        <div className="grid gap-3 p-4 md:grid-cols-[minmax(180px,1fr)_220px_180px_180px_auto]">
          <label className="relative">
            <Search
              className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              size={16}
            />
            <input
              className="h-10 w-full rounded-lg border border-line pl-9 pr-3 text-sm"
              placeholder="Mã, tên dự án hoặc nội dung"
              value={search}
              onChange={(event) => {
                setSearch(event.target.value);
                setPage(1);
              }}
            />
          </label>
          <FormSelect
            label=""
            aria-label="Trạng thái"
            value={status}
            onChange={(event) => {
              setStatus(event.target.value as RequestStatus | "ALL");
              setPage(1);
            }}
          >
            <option value="ALL">Tất cả trạng thái</option>
            {statuses.map((item) => (
              <option key={item} value={item}>
                {statusLabels[item]}
              </option>
            ))}
          </FormSelect>
          <FormSelect
            label=""
            aria-label="Tháng"
            value={month === "" ? "" : String(month)}
            onChange={(event) => {
              setMonth(event.target.value ? Number(event.target.value) : "");
              setPage(1);
            }}
          >
            <option value="">Tất cả tháng</option>
            {Array.from({ length: 12 }, (_, i) => i + 1).map((item) => (
              <option key={item} value={item}>
                Tháng {item}
              </option>
            ))}
          </FormSelect>
          <FormSelect
            label=""
            aria-label="Năm"
            value={year === "" ? "" : String(year)}
            onChange={(event) => {
              setYear(event.target.value ? Number(event.target.value) : "");
              setPage(1);
            }}
          >
            <option value="">Tất cả năm</option>
            {[2026, 2025, 2024, 2023].map((item) => (
              <option key={item} value={item}>
                {item}
              </option>
            ))}
          </FormSelect>
          <Button
            variant="secondary"
            className="self-end"
            onClick={clearFilters}
          >
            Xóa bộ lọc
          </Button>
        </div>
      </Card>

      <Card className="mb-5">
        <div className="flex items-center justify-between border-b border-line px-5 py-3">
          <p className="flex items-center gap-2 text-xs font-medium text-muted">
            <SlidersHorizontal size={14} />
            {filtered.length} yêu cầu
          </p>
          {selectedId !== null && (
            <Button variant="ghost" size="sm" onClick={clearForm}>
              <X size={14} />
              Bỏ chọn
            </Button>
          )}
        </div>
        {query.isPending ? (
          <LoadingState label="Đang tải danh sách" />
        ) : query.isError ? (
          <ErrorState
            error={query.error}
            onRetry={() => void query.refetch()}
          />
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>STT</th>                 
                    <th>Ngày gửi</th>
                    <th>Số quản lý dự án</th>
                    <th>Bộ phận</th>
                    <th>Người phụ trách</th>
                    <th>Tên dự án</th>
                    <th>Nội dung công việc</th>
                    <th>File</th>
                    <th>Ngày bàn giao</th>
                    <th>Ghi chú</th>
                    <th>Tiến độ</th>
                    <th>Ngày nhập Company</th>
                    <th>JP</th>
                    <th>OP</th>
                    <th>Giờ dự kiến</th>
                    <th>Giờ thực tế</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((request, index) => (
                    <tr
                      key={request.id}
                      onClick={() => selectRequest(request)}
                      className={`cursor-pointer ${selectedId === request.id ? "bg-blue-50 outline outline-1 outline-blue-200" : ""}`}
                    >
                      <td>{(page - 1) * pageSize + index + 1}</td>
                      <td>
                        {formatDateTime(
                          request.createdAt ?? request.enteredAt,
                        )}
                      </td>
                      <td>
                        {request.projectManagementNumber ??
                          request.requestCode ??
                          "—"}
                      </td>
                      <td>
                        {request.businessDivisionName ??
                          request.department ??
                          "—"}
                      </td>
                      <td>{isCustomer ? (request.requestedByUsername ?? "—") : (request.departmentContactPerson ?? "—")}</td>
                      <td>{request.projectName ?? request.title}</td>
                      <td>
                        <p
                          className="max-w-[360px] truncate"
                          title={request.workContent ?? request.description}
                        >
                          {request.workContent ?? request.description}
                        </p>
                      </td>
                      <td>
                        {request.fileType ?? request.deliveryFormat ?? "—"}
                      </td>
                      <td>
                        {formatDateTime(
                          request.desiredDeliveryDatetime ??
                          request.desiredDeliveryDate ??
                          request.deadline,
                        )}
                      </td>
                      <td>
                        <p
                          className="max-w-[220px] truncate"
                          title={request.remarks ?? undefined}
                        >
                          {request.remarks ?? "—"}
                        </p>
                      </td>
                      <td>
                        <StatusBadge
                          status={
                            (request.progressStatus as RequestStatus) ??
                            request.status
                          }
                        />
                      </td>
                      <td>{formatDateTime(request.companyInputDate)}</td>
                      <td>{request.jp ?? "—"}</td>
                      <td>{request.op ?? "—"}</td>
                      <td>{formatHours(request.estimatedHours)}</td>
                      <td>
                        {formatHours(
                          request.actualWorkHours ?? request.confirmedHours,
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {!rows.length && (
              <EmptyState
                title="Không có yêu cầu phù hợp"
                description="Thay đổi bộ lọc hoặc tạo yêu cầu mới."
              />
            )}
            <div className="flex items-center justify-between border-t border-line px-5 py-3">
              <p className="text-xs text-muted">
                Trang {page}/{totalPages}
              </p>
              <div className="flex gap-2">
                <Button
                  variant="secondary"
                  size="sm"
                  disabled={page <= 1}
                  onClick={() => setPage((value) => value - 1)}
                >
                  Trước
                </Button>
                <Button
                  variant="secondary"
                  size="sm"
                  disabled={page >= totalPages}
                  onClick={() => setPage((value) => value + 1)}
                >
                  Sau
                </Button>
              </div>
            </div>
          </>
        )}
      </Card>

      <div className="grid items-start gap-5 lg:grid-cols-2">
        <Card>
          <div className="border-b border-line px-5 py-4">
            <p className="text-sm font-bold">
              {isCompany
                ? "Cập nhật xử lý"
                : createMode
                  ? "Gửi yêu cầu"
                  : "Cập nhật yêu cầu"}
            </p>
            <p className="mt-1 text-xs text-muted">
              {isCompany
                ? "Các trường được phân quyền công ty xử lý."
                : createMode
                  ? "Nhập thông tin Work Request mới."
                  : "Chỉnh sửa yêu cầu đang được chọn."}
            </p>
          </div>
          <div
            className="p-5"
            onClick={(event) => {
              if (event.target === event.currentTarget) beginCreateFromLatest();
            }}
          >
            {isCompany ? (
              selectedId !== null && selectedRequest ? (
                <>
                  {selected.isError ? (
                    <ErrorState
                      error={selected.error}
                      onRetry={() => void selected.refetch()}
                    />
                  ) : (
                    <>
                      <div className="grid gap-4 md:grid-cols-2">
                        <FormSelect
                          label="Trạng thái"
                          value={processingStatus}
                          onChange={(event) =>
                            setProcessingStatus(
                              event.target.value as RequestStatus,
                            )
                          }
                        >
                          {statuses.map((item) => (
                            <option key={item} value={item}>
                              {statusLabels[item]}
                            </option>
                          ))}
                        </FormSelect>
                        <FormInput
                          label="Giờ dự kiến"
                          type="number"
                          min="0"
                          step="0.01"
                          value={estimatedHours}
                          onChange={(event) =>
                            setEstimatedHours(event.target.value)
                          }
                        />
                        <FormInput
                          label="Giờ thực tế"
                          type="number"
                          min="0"
                          step="0.01"
                          value={actualHours}
                          onChange={(event) =>
                            setActualHours(event.target.value)
                          }
                        />
                        <FormSelect
                          label="JP"
                          value={jp}
                          onChange={(event) => setJp(event.target.value)}
                        >
                          <option value="">Chọn nhân viên JP</option>
                          {staff.data?.map((item) => (
                            <option key={item.id} value={item.fullName}>
                              {item.fullName}
                            </option>
                          ))}
                        </FormSelect>
                        <FormSelect
                          label="OP"
                          value={op}
                          onChange={(event) => setOp(event.target.value)}
                        >
                          <option value="">Chọn nhân viên OP</option>
                          {staff.data?.map((item) => (
                            <option key={item.id} value={item.fullName}>
                              {item.fullName}
                            </option>
                          ))}
                        </FormSelect>
                        <FormInput
                          label="Ngày nhập Company"
                          type="date"
                          value={companyInputDate}
                          onChange={(event) =>
                            setCompanyInputDate(event.target.value)
                          }
                        />
                        <FormTextarea
                          className="md:col-span-2"
                          label="Nội dung xử lý"
                          value={processingContent}
                          onChange={(event) =>
                            setProcessingContent(event.target.value)
                          }
                        />
                      </div>
                      {processingMutation.isError && (
                        <p role="alert" className="mt-4 text-sm text-red-700">
                          Không thể cập nhật yêu cầu.
                        </p>
                      )}
                      <div className="mt-4 flex justify-end border-t border-line pt-4">
                        <Button
                          disabled={processingMutation.isPending}
                          onClick={() => processingMutation.mutate()}
                        >
                          <Check size={15} />
                          {processingMutation.isPending
                            ? "Đang cập nhật…"
                            : "Cập nhật"}
                        </Button>
                      </div>
                    </>
                  )}
                </>
              ) : (
                <EmptyState
                  title="Chưa chọn Work Request"
                  description="Chọn một dòng trong bảng để cập nhật xử lý."
                />
              )
            ) : (
              <>
                {customerMutation.isError && (
                  <p role="alert" className="mb-4 text-sm text-red-700">
                    Không thể lưu yêu cầu.
                  </p>
                )}
                <div className="grid gap-4 sm:grid-cols-2">
                  <FormInput
                    label="Mã yêu cầu"
                    required={false}
                    disabled
                    placeholder={createMode ? "Tự động sinh khi gửi" : undefined}
                    value={requestCode}
                    onChange={(event) => setRequestCode(event.target.value)}
                  />
                  <FormInput
                    label="Bộ phận"
                    value={formDepartment}
                    onChange={(event) => setFormDepartment(event.target.value)}
                  />
                  <FormInput
                    label="Tên dự án"
                    required
                    value={projectTitle}
                    onChange={(event) => setProjectTitle(event.target.value)}
                  />
                  <FormInput
                    label="数量"
                    type="number"
                    min="0"
                    step="1"
                    value={quantity}
                    onChange={(event) => setQuantity(event.target.value)}
                  />
                  <FormSelect
                    label="Định dạng bàn giao"
                    value={deliveryFormat}
                    onChange={(event) =>
                      setDeliveryFormat(
                        event.target.value as typeof deliveryFormat,
                      )
                    }
                  >
                    {formats.map((item) => (
                      <option key={item}>{item}</option>
                    ))}
                  </FormSelect>
                  <FormInput
                    label="Ngày gửi"
                    type="date"
                    value={
                      createMode
                        ? toDateInput(new Date().toISOString())
                        : toDateInput(
                            selectedRequest?.enteredAt ??
                              selectedRequest?.createdAt,
                          )
                    }
                    readOnly
                  />
                  <FormInput
                    label="Ngày bàn giao"
                    type="datetime-local"
                    value={deadline}
                    onChange={(event) => setDeadline(event.target.value)}
                  />
                  <FormTextarea
                    className="sm:col-span-2"
                    label="Nội dung công việc"
                    required
                    value={projectDescription}
                    onChange={(event) =>
                      setProjectDescription(event.target.value)
                    }
                  />
                  <FormTextarea
                    className="sm:col-span-2"
                    label="Ghi chú"
                    value={note}
                    onChange={(event) => setNote(event.target.value)}
                  />
                </div>
               
                <div className="mt-4 flex justify-end gap-2 border-t border-line pt-4">
                  {selectedId !== null && createMode && (
                    <Button variant="secondary" onClick={clearForm}>
                      Hủy
                    </Button>
                  )}
                  <Button
                    disabled={
                      (createMode &&
                        (!projectTitle.trim() ||
                          !projectDescription.trim())) ||
                      (!createMode &&
                        (!projectTitle.trim() || !projectDescription.trim())) ||
                      customerMutation.isPending
                    }
                    onClick={() => customerMutation.mutate()}
                  >
                    {customerMutation.isPending
                      ? createMode
                        ? "Đang gửi…"
                        : "Đang cập nhật…"
                      : createMode
                        ? "Gửi yêu cầu"
                        : "Cập nhật"}
                  </Button>
                </div>
              </>
            )}
          </div>
        </Card>

        <Card>
          <div className="border-b border-line px-5 py-4">
            <p className="text-sm font-bold">Lịch sử cập nhật</p>
            <p className="mt-1 text-xs text-muted">
              Toàn bộ hoạt động của Customer và Company theo thời gian
            </p>
          </div>
          <div className="max-h-[520px] overflow-y-auto p-5">
            {selectedId === null ? (
              <EmptyState
                title="Chưa có yêu cầu được chọn"
                description="Lịch sử sẽ hiển thị sau khi chọn một dòng."
              />
            ) : history.isPending || events.isPending ? (
              <LoadingState label="Đang tải lịch sử" />
            ) : history.isError || events.isError ? (
              <ErrorState
                error={history.error ?? events.error}
                onRetry={() => {
                  void history.refetch();
                  void events.refetch();
                }}
              />
            ) : activityFeed.length ? (
              <div className="relative ml-2 space-y-4 before:absolute before:bottom-4 before:left-4 before:top-4 before:w-px before:bg-line">
                {activityFeed.map((activity) => {
                  const isCompany = activity.role === "COMPANY";
                  const actionLabel =
                    activity.actionType === "CREATE"
                      ? "Tạo Work Request"
                      : activity.actionType === "STATUS_UPDATE"
                        ? "Cập nhật trạng thái"
                        : activity.actionType === "PROCESS_UPDATE"
                          ? "Cập nhật xử lý"
                          : "Cập nhật Work Request";
                  return (
                    <div key={activity.id} className="relative flex gap-4">
                      <div
                        className={`relative z-10 grid size-8 shrink-0 place-items-center rounded-full ring-4 ring-white ${
                          isCompany
                            ? "bg-blue-100 text-blue-700"
                            : "bg-purple-100 text-purple-700"
                        }`}
                      >
                        {isCompany ? <Building2 size={14} /> : <UserRound size={14} />}
                      </div>
                      <div
                        className={`flex-1 rounded-xl border p-4 ${
                          isCompany
                            ? "border-blue-200 bg-blue-50/30"
                            : "border-purple-200 bg-purple-50/30"
                        }`}
                      >
                        <div className="flex flex-wrap items-start justify-between gap-2">
                          <div>
                            <p className="text-sm font-bold text-ink">{activity.actorName}</p>
                            <p className={`mt-1 text-[10px] font-bold uppercase ${isCompany ? "text-blue-700" : "text-purple-700"}`}>
                              {isCompany ? "Company" : "Customer"} · {actionLabel}
                            </p>
                          </div>
                          <p className="flex items-center gap-1 text-[11px] text-muted">
                            <Clock3 size={12} />
                            {formatHistoryDateTime(activity.time)}
                          </p>
                        </div>
                        <p className="mt-3 text-xs text-slate-700">
                          {isCompany
                            ? "Company đã cập nhật thông tin xử lý của Work Request."
                            : "Customer đã tạo hoặc cập nhật thông tin yêu cầu."}
                        </p>
                        {(activity.jp || activity.op || activity.estimated != null || activity.actual != null) && (
                          <div className="mt-3 flex flex-wrap gap-2 text-xs">
                            {activity.jp && <span className="rounded-md bg-white px-2 py-1">JP: {activity.jp}</span>}
                            {activity.op && <span className="rounded-md bg-white px-2 py-1">OP: {activity.op}</span>}
                            {activity.estimated != null && <span className="rounded-md bg-white px-2 py-1">Giờ dự kiến: {formatHours(activity.estimated)}</span>}
                            {activity.actual != null && <span className="rounded-md bg-white px-2 py-1">Giờ thực tế: {formatHours(activity.actual)}</span>}
                            {activity.status && <span className="rounded-md bg-white px-2 py-1">Trạng thái: {statusLabels[activity.status as RequestStatus] ?? activity.status}</span>}
                          </div>
                        )}
                        {activity.assignee && (
                          <p className="mt-3 border-t border-line pt-2 text-[11px] text-muted">
                            Người đảm nhận: {activity.assignee}
                          </p>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            ) : (
              <EmptyState
                title="Chưa có lịch sử"
                description="Lịch sử gửi yêu cầu sẽ xuất hiện tại đây."
              />
            )}
          </div>
        </Card>
      </div>
    </>
  );
}

