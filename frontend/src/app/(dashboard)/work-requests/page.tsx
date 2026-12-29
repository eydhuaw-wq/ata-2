"use client";

import { Suspense, useEffect, useMemo, useState } from "react";
import { createPortal } from "react-dom";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useSearchParams } from "next/navigation";
import { Check, RotateCcw, Search } from "lucide-react";
import { workRequestsApi } from "@/features/work-requests/work-requests.api";
import {
  buildWorkRequestActivityFeed,
  sumWorkRequestActivityHours,
} from "@/features/work-requests/work-request-activity";
import {
  displayWorkRequestStatus,
  workRequestStatusLabels,
} from "@/features/work-requests/work-request-status";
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
import { formatDateTime, formatHours, getJapanDateInput, japanDateTimeToInstant, toDateInput, toDateTimeInput } from "@/lib/utils";
import { getErrorMessage } from "@/lib/api/client";
import type { RequestStatus, WorkRequest } from "@/types/api";
import { useAuthStore } from "@/stores/auth-store";
import { toast } from "sonner";
import { AuthGate } from "@/components/auth/auth-gate";

const statuses: RequestStatus[] = [
  "ATA_INPUT",
  "ATA_CORRECTING",
  "ATA_INTERNAL_1",
  "ATA_INTERNAL_2",
  "ATA_INTERNAL_3",
  "ATA_INTERNAL_4",
  "ATA_COMPLETED",
  "DTP_RECEIVED_PENDING",
  "DTP_IN_PROGRESS",
  "DTP_DELIVERED",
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
const validDtpStatuses = (status: RequestStatus): RequestStatus[] => {
  if ([ "ATA_INPUT", "ATA_INTERNAL_1", "ATA_INTERNAL_2", "ATA_INTERNAL_3", "ATA_INTERNAL_4" ].includes(status)) {
    return ["DTP_RECEIVED_PENDING"];
  }
  if (status === "DTP_RECEIVED_PENDING") return ["DTP_IN_PROGRESS"];
  if (status === "DTP_IN_PROGRESS") return ["DTP_DELIVERED"];
  return [];
};

export default function WorkRequestsPage() {
  return (
    <AuthGate roles={["STAFF", "CUSTOMER"]}>
      <Suspense fallback={<LoadingState label="作業依頼を読み込み中" />}>
        <WorkRequestsContent />
      </Suspense>
    </AuthGate>
  );
}

function WorkRequestsContent() {
  const searchParams = useSearchParams();
  const roles = useAuthStore((state) => state.roles);
  const accountIdentity = useAuthStore((state) => state.username);
  const accountUsername = accountIdentity?.includes("@")
    ? accountIdentity.slice(0, accountIdentity.indexOf("@"))
    : accountIdentity;
  const isAdmin = roles.includes("ADMIN");
  const isCompany = roles.includes("STAFF");
  const isCustomer = roles.includes("CUSTOMER");
  const queryClient = useQueryClient();
  const [search, setSearch] = useState(searchParams.get("search") ?? "");
  const [status, setStatus] = useState<RequestStatus | "ALL">("ALL");
  const [month, setMonth] = useState<number | "">(() => {
    const value = Number(searchParams.get("month"));
    return value >= 1 && value <= 12 ? value : "";
  });
  const [year, setYear] = useState<number | "">(() => {
    const value = Number(searchParams.get("year"));
    return Number.isFinite(value) && value > 0 ? value : "";
  });
  const [assigneeId, setAssigneeId] = useState<number | "">("");
  const [projectNameFilter, setProjectNameFilter] = useState("");
  const [page, setPage] = useState(1);
  const [selectedId, setSelectedId] = useState<number | null>(() => {
    const value = searchParams.get("selectedId");
    return value && Number.isFinite(Number(value)) ? Number(value) : null;
  });
  const [createMode, setCreateMode] = useState(isCustomer && !searchParams.get("selectedId"));
  useEffect(() => {
    const value = searchParams.get("selectedId");
    const nextId = value && Number.isFinite(Number(value)) ? Number(value) : null;
    queueMicrotask(() => {
      setSelectedId((current) => current === nextId ? current : nextId);
      if (nextId !== null) {
        setCreateMode(false);
      }
    });
  }, [searchParams]);

  useEffect(() => {
    if (selectedId === null) return;
    const timer = window.setTimeout(() => {
      document.getElementById(`work-request-${selectedId}`)?.scrollIntoView({ behavior: "smooth", block: "center" });
    }, 150);
    return () => window.clearTimeout(timer);
  }, [selectedId]);

  const [requestCode, setRequestCode] = useState("");
  const [formDepartment, setFormDepartment] = useState("");
  const [departmentContactPerson, setDepartmentContactPerson] = useState(accountUsername ?? "");
  const [projectTitle, setProjectTitle] = useState("");
  const [projectDescription, setProjectDescription] = useState("");
  const [deliveryFormat, setDeliveryFormat] =
    useState<(typeof formats)[number]>("OTHER");
  const [deadline, setDeadline] = useState("");
  const [note, setNote] = useState("");
  const [revisionNote, setRevisionNote] = useState("");
  const [quantity, setQuantity] = useState("0");
  const [processingStatus, setProcessingStatus] = useState<RequestStatus | "">(
    "",
  );
  const [customerStatus, setCustomerStatus] = useState<RequestStatus | "">("");
  const [estimatedHours, setEstimatedHours] = useState("");
  const [actualHours, setActualHours] = useState("");
  const [processingContent, setProcessingContent] = useState("");
  const [jp, setJp] = useState("");
  const [op, setOp] = useState("");
  const [companyInputDate, setCompanyInputDate] = useState("");
  const [processingValidationError, setProcessingValidationError] = useState("");

  useEffect(() => {
    if (isCustomer && accountUsername) {
      setDepartmentContactPerson(accountUsername);
    }
  }, [accountUsername, isCustomer]);

  const query = useQuery({
    queryKey: ["work-requests", { status, search, month, year, assigneeId, projectNameFilter }],
    queryFn: () =>
      workRequestsApi.list({
        status: status === "ALL" ? undefined : status,
        search: search.trim() || undefined,
        month: month || undefined,
        year: year || undefined,
        assigneeId: assigneeId || undefined,
        projectName: projectNameFilter.trim() || undefined,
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
  const statusHistory = useQuery({
    queryKey: ["work-request", selectedId, "status-history"],
    queryFn: () => workRequestsApi.statusHistory(selectedId!),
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
  const filtered = useMemo(() => query.data ?? [], [query.data]);
  const selectedRequest = selected.data ?? null;
  const deliveredCount = useMemo(
    () => (statusHistory.data ?? []).filter((item) => item.newStatus === "DTP_DELIVERED").length,
    [statusHistory.data],
  );
  const validAtaStatuses = useMemo((): RequestStatus[] => {
    if (!selectedRequest) return [];
    if (selectedRequest.status === "ATA_INPUT") return [];
    if (selectedRequest.status === "DTP_DELIVERED") {
      const options: RequestStatus[] = deliveredCount >= 1 ? ["ATA_COMPLETED"] : [];
      if (deliveredCount <= 4) options.unshift("ATA_CORRECTING");
      return options;
    }
    if (selectedRequest.status === "ATA_CORRECTING") {
      const internalStatuses: RequestStatus[] = [
        "ATA_INTERNAL_1",
        "ATA_INTERNAL_2",
        "ATA_INTERNAL_3",
        "ATA_INTERNAL_4",
      ];
      return deliveredCount >= 1 && deliveredCount <= 4
        ? [internalStatuses[deliveredCount - 1]]
        : [];
    }
    return [];
  }, [deliveredCount, selectedRequest]);
  useEffect(() => {
    if (!selectedRequest || createMode) return;
    queueMicrotask(() => {
      setRequestCode(selectedRequest.projectManagementNumber ?? selectedRequest.requestCode ?? "");
      setQuantity(String(selectedRequest.quantity ?? 0));
      setFormDepartment(selectedRequest.businessDivisionName ?? selectedRequest.department ?? "");
      setDepartmentContactPerson(
        isCustomer
          ? accountUsername ?? selectedRequest.requestedByUsername ?? selectedRequest.departmentContactPerson ?? ""
          : selectedRequest.departmentContactPerson ?? "",
      );
      setProjectTitle(selectedRequest.title);
      setProjectDescription(selectedRequest.description);
      setDeliveryFormat(selectedRequest.deliveryFormat ?? "OTHER");
      setDeadline(toDateTimeInput(
        selectedRequest.desiredDeliveryDatetime ??
        selectedRequest.desiredDeliveryDate ??
        selectedRequest.deadline,
      ));
      setNote(selectedRequest.note ?? "");
      setProcessingStatus(validDtpStatuses(selectedRequest.status)[0] ?? selectedRequest.status);
      setCustomerStatus(validAtaStatuses[0] ?? selectedRequest.status);
      setEstimatedHours(selectedRequest.estimatedHours == null ? "" : String(selectedRequest.estimatedHours));
      setActualHours(selectedRequest.confirmedHours == null ? "" : String(selectedRequest.confirmedHours));
      setJp(selectedRequest.jp ?? "");
      setOp(selectedRequest.op ?? "");
      setProcessingContent(selectedRequest.processingContent ?? "");
      setCompanyInputDate(getJapanDateInput());
    });
  }, [selectedRequest, createMode, validAtaStatuses]);
  const rows = filtered;

  const clearForm = () => {
    setSelectedId(null);
    setCreateMode(isCustomer);
    setRequestCode("");
    setFormDepartment("");
    setDepartmentContactPerson(isCustomer ? accountUsername ?? "" : "");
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

  useEffect(() => {
    if (
      query.isSuccess &&
      selectedId !== null &&
      !filtered.some((request) => request.id === selectedId)
    ) {
      clearForm();
    }
  }, [query.isSuccess, filtered, selectedId, isCustomer]);

  const selectRequest = (request: WorkRequest) => {
    setCreateMode(false);
    setSelectedId(request.id);
    setRequestCode(request.projectManagementNumber ?? request.requestCode ?? "");
    setFormDepartment(request.businessDivisionName ?? request.department ?? "");
    setDepartmentContactPerson(
      isCustomer
        ? accountUsername ?? request.requestedByUsername ?? request.departmentContactPerson ?? ""
        : request.departmentContactPerson ?? "",
    );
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
    setCompanyInputDate(getJapanDateInput());
  };

  const beginCreateFromLatest = () => {
    if (!isCustomer || createMode) return;
    const latest = filtered[0];
    setCreateMode(true);
    setRequestCode("");
    setFormDepartment(latest?.businessDivisionName ?? latest?.department ?? "");
    setDepartmentContactPerson(accountUsername ?? latest?.requestedByUsername ?? latest?.departmentContactPerson ?? "");
    setDeliveryFormat(latest?.deliveryFormat ?? "OTHER");
    setProjectTitle("");
    setProjectDescription("");
    setDeadline("");
    setNote(latest?.note ?? "");
    setRevisionNote("");
  };

  const customerMutation = useMutation({
    mutationFn: async () => {
      if (selectedId !== null && !createMode) {
        const updated = await workRequestsApi.update(selectedId, {
            title: projectTitle.trim(),
            description: projectDescription.trim(),
            deadline: deadline || null,
            deadlineDatetime: deadline
              ? japanDateTimeToInstant(deadline)
              : null,
            requestCode: selectedRequest?.requestCode ?? undefined,
            department: formDepartment.trim() || null,
            deliveryFormat,
            note: note.trim() || null,
            inputDate: getJapanDateInput(),
            projectManagementNumber: requestCode.trim() || null,
            businessDivisionName: formDepartment.trim() || null,
            departmentContactPerson: (accountUsername ?? departmentContactPerson.trim()) || null,
            projectName: projectTitle.trim(),
            workContent: projectDescription.trim(),
            fileType: deliveryFormat,
            desiredDeliveryDate: deadline ? deadline.slice(0, 10) : null,
            remarks: note.trim() || null,
            quantity: quantity === "" ? 0 : Number(quantity),
            comment: revisionNote.trim() || "顧客が依頼を更新しました",
          });
        if (
          customerStatus &&
          validAtaStatuses.includes(customerStatus as RequestStatus) &&
          customerStatus !== selectedRequest?.status
        ) {
          return workRequestsApi.updateStatus(selectedId, customerStatus as RequestStatus);
        }
        return updated;
      }
      return workRequestsApi.create({
            title: projectTitle.trim(),
            description: projectDescription.trim(),
            deadline: deadline || null,
            deadlineDatetime: deadline
              ? japanDateTimeToInstant(deadline)
              : null,
            requestCode: requestCode.trim() || null,
            department: formDepartment.trim() || null,
            deliveryFormat,
            note: note.trim() || null,
            inputDate: getJapanDateInput(),
            projectManagementNumber: requestCode.trim() || null,
            businessDivisionName: formDepartment.trim() || null,
            departmentContactPerson: (accountUsername ?? departmentContactPerson.trim()) || null,
            projectName: projectTitle.trim(),
            workContent: projectDescription.trim(),
            fileType: deliveryFormat,
            desiredDeliveryDate: deadline ? deadline.slice(0, 10) : null,
            remarks: note.trim() || null,
            quantity: quantity === "" ? 0 : Number(quantity),
            estimatedHours: 0,
          });
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["work-requests"] });
      await queryClient.invalidateQueries({ queryKey: ["work-request"] });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "history"],
      });
      toast.success(
        selectedId !== null && !createMode
          ? "作業依頼を更新しました"
          : "作業依頼を登録しました",
      );
      if (createMode) {
        clearForm();
      }
    },
    onError: () => toast.error("入力内容をご確認ください"),
  });

  const deliveryDateMutation = useMutation({
    mutationFn: () => workRequestsApi.update(selectedId!, {
      desiredDeliveryDate: deadline ? deadline.slice(0, 10) : null,
      deadlineDatetime: deadline ? japanDateTimeToInstant(deadline) : null,
      comment: isAdmin
        ? "管理者が納品希望日を変更しました"
        : "スタッフが納品希望日を変更しました",
    }),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["work-requests"] });
      await queryClient.invalidateQueries({ queryKey: ["work-request", selectedId] });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "history"],
      });
      await queryClient.invalidateQueries({
        queryKey: ["work-request", selectedId, "events"],
      });
      toast.success("納品希望日を更新しました");
    },
    onError: (error) => toast.error(getErrorMessage(error)),
  });

  const processingMutation = useMutation({
    mutationFn: () =>
      workRequestsApi.updateProcessing(selectedId!, {
        estimatedHours: estimatedHours === "" ? null : Number(estimatedHours),
        confirmedHours: actualHours === "" ? null : Number(actualHours),
        jp: jp || null,
        op: op || null,
        processingContent: processingContent || null,
        companyInputDate: getJapanDateInput(),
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
      toast.success("進捗を更新しました");
    },
    onError: (error) => {
      const message = getErrorMessage(error);
      setProcessingValidationError(message);
      toast.error(message);
    },
  });

  const activityFeed = useMemo(
    () => buildWorkRequestActivityFeed(selectedId, history.data, events.data, isCompany),
    [selectedId, history.data, events.data, isCompany],
  );
  const activityTotals = useMemo(
    () => sumWorkRequestActivityHours(activityFeed),
    [activityFeed],
  );

  const clearFilters = () => {
    setSearch("");
    setStatus("ALL");
    setMonth("");
    setYear("");
    setAssigneeId("");
    setProjectNameFilter("");
    setPage(1);
  };

  return (
    <>
      <PageHeader
        title=""
        description=""
      />
      {(!isCompany || selectedId !== null) && (
        <Card className="mb-5 overflow-hidden">
          <div className="p-4">
            <div id="work-request-editor-slot" className="min-w-0" />
          </div>
        </Card>
      )}
      <Card className="work-request-filters mb-5">
        <div className="grid gap-3 p-4 md:grid-cols-2 xl:grid-cols-[minmax(160px,1fr)_minmax(180px,1.2fr)_minmax(160px,1fr)_minmax(160px,1fr)_minmax(160px,1fr)_auto_auto] xl:items-center">
          <div className="flex h-10 min-w-0 items-center gap-2">
            <span className="shrink-0 text-xs font-semibold text-slate-600">入力日</span>
            <select
              aria-label="入力年"
              className="h-10 min-w-0 flex-1 rounded-lg border border-line bg-white px-2 text-xs"
              value={year === "" ? "" : String(year)}
              onChange={(event) => {
                setYear(event.target.value ? Number(event.target.value) : "");
                setPage(1);
              }}
            >
              <option value="">全期間</option>
              {[2026, 2025, 2024, 2023].map((item) => (
                <option key={item} value={item}>{item}年</option>
              ))}
            </select>
            <select
              aria-label="入力月"
              className="h-10 min-w-0 flex-1 rounded-lg border border-line bg-white px-2 text-xs"
              value={month === "" ? "" : String(month)}
              onChange={(event) => {
                setMonth(event.target.value ? Number(event.target.value) : "");
                setPage(1);
              }}
            >
              <option value="">全月</option>
              {Array.from({ length: 12 }, (_, i) => i + 1).map((item) => (
                <option key={item} value={item}>{item}月</option>
              ))}
            </select>
          </div>
          <label className="flex min-w-0 items-center gap-2 text-xs font-semibold text-slate-600">
            <span className="shrink-0">案件管理番号</span>
            <span className="relative min-w-0 flex-1">
              <Search
                className="absolute left-2 top-1/2 -translate-y-1/2 text-slate-400"
                size={14}
              />
              <input
                className="h-8 w-full rounded-lg border border-line pl-7 pr-2 text-xs"
                placeholder="案件管理番号"
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value);
                  setPage(1);
                }}
              />
            </span>
          </label>
          <FormSelect
            className="min-w-0 text-xs [&>select]:h-8 [&>select]:px-2 [&>select]:py-1 [&>select]:text-xs"
            label="部門担当者"
            aria-label="部門担当者"
            value={assigneeId === "" ? "" : String(assigneeId)}
            onChange={(event) => {
              setAssigneeId(event.target.value ? Number(event.target.value) : "");
              setPage(1);
            }}
          >
            <option value="">すべて</option>
            {staff.data?.map((item) => (
              <option key={item.id} value={item.id}>{item.fullName}</option>
            ))}
          </FormSelect>
          <label className="flex min-w-0 items-center gap-2 text-xs font-semibold text-slate-600">
            <span className="shrink-0">案件名</span>
            <span className="relative min-w-0 flex-1">
              <Search
                className="absolute left-2 top-1/2 -translate-y-1/2 text-slate-400"
                size={14}
              />
              <input
                className="h-8 w-full rounded-lg border border-line pl-7 pr-2 text-xs"
                placeholder="案件名"
                value={projectNameFilter}
                onChange={(event) => {
                  setProjectNameFilter(event.target.value);
                  setPage(1);
                }}
              />
            </span>
          </label>
          <FormSelect
            className="min-w-0 text-xs [&>select]:h-10 [&>select]:px-2 [&>select]:py-1 [&>select]:text-xs"
            label="進捗状況"
            aria-label="進捗状況"
            value={status}
            onChange={(event) => {
              setStatus(event.target.value as RequestStatus | "ALL");
              setPage(1);
            }}
          >
            <option value="ALL">すべて</option>
            {statuses.map((item) => (
              <option key={item} value={item}>{workRequestStatusLabels[item]}</option>
            ))}
          </FormSelect>
          <Button
            variant="secondary"
            className="h-10 shrink-0 gap-2"
            onClick={() => { setPage(1); void query.refetch(); }}
          >
            <Search size={16} />
            検索
          </Button>
          <Button
            variant="secondary"
            className="h-10 shrink-0 gap-2"
            onClick={clearFilters}
          >
            <RotateCcw size={16} />
            リセット
          </Button>
        </div>
      </Card>

      <div id="work-request-table" className="scroll-mt-4">
      <Card className="mb-5">
        {query.isPending ? (
          <LoadingState label="一覧を読み込み中" />
        ) : query.isError ? (
          <ErrorState
            error={query.error}
            onRetry={() => void query.refetch()}
          />
        ) : (
          <>
            <div className="work-request-table-wrap table-wrap">
              <table className="work-request-table">
                <thead>
                  <tr>
                    <th>番号</th>
                    <th>依頼日</th>
                    <th>案件管理番号</th>
                    <th>部署</th>
                    <th>担当者</th>
                    <th>案件名</th>
                    <th>作業内容</th>
                    <th>ファイル</th>
                    <th>納品予定日</th>
                    <th>備考</th>
                    <th>進捗状況</th>
                    <th>会社入力日</th>
                    <th>JP</th>
                    <th>OP</th>
                    <th>予定時間</th>
                    <th>実績時間</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((request, index) => (
                    <tr
                      key={request.id}
                      id={`work-request-${request.id}`}
                      onClick={() => selectRequest(request)}
                      className={`cursor-pointer ${selectedId === request.id ? "work-request-row-selected" : ""}`}
                    >
                      <td>{index + 1}</td>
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
                          className="whitespace-normal break-words leading-[1.65]"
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
                          className="whitespace-normal break-words leading-[1.65]"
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
                title="該当する作業依頼がありません"
                description="検索条件を変更するか、新しい依頼を登録してください。"
              />
            )}
          </>
        )}
      </Card>
      </div>

      {(!isCompany || selectedId !== null) &&
        typeof document !== "undefined" &&
        document.getElementById("work-request-editor-slot") &&
        createPortal(
        <Card>       
          <div
            className="p-3"
            onClick={(event) => {
              if (!isAdmin && event.target === event.currentTarget) beginCreateFromLatest();
            }}
          >
            {isAdmin || isCompany ? (
              selected.isError ? (
                <ErrorState
                  error={selected.error}
                  onRetry={() => void selected.refetch()}
                />
              ) : selected.isPending ? (
                <LoadingState label="作業依頼を読み込み中" />
              ) : selectedId !== null && selectedRequest ? (
                <div className="grid grid-cols-1 gap-2 md:grid-cols-2 xl:grid-cols-4">
                  <FormInput
                    className="xl:col-start-1 xl:row-start-1"
                    label="入力日"
                    value={formatDateTime(selectedRequest.inputDate ?? selectedRequest.enteredAt ?? selectedRequest.createdAt)}
                    disabled
                  />
                  <FormInput
                    className="xl:col-start-2 xl:row-start-1"
                    label="部門担当者"
                    value={departmentContactPerson}
                    disabled
                  />
                  <FormSelect
                    className="xl:col-start-3 xl:row-start-1"
                    label="納品ファイル形式"
                    value={deliveryFormat}
                    disabled
                  >
                    {formats.map((item) => (
                      <option key={item} value={item}>{item}</option>
                    ))}
                  </FormSelect>
                  <FormTextarea
                    className="compact-textarea xl:col-start-4 xl:row-start-1"
                    label="備考欄"
                    value={note}
                    disabled
                  />
                  <FormInput
                    className="xl:col-start-1 xl:row-start-2"
                    label="案件管理番号"
                    value={requestCode}
                    disabled
                  />
                  <FormInput
                    className="xl:col-start-2 xl:row-start-2"
                    label="案件名"
                    value={projectTitle}
                    disabled
                  />
                  <FormInput
                    className="xl:col-start-3 xl:row-start-2"
                    label="納品希望日"
                    type="datetime-local"
                    required
                    value={deadline}
                    onChange={(event) => setDeadline(event.target.value)}
                  />
                  <FormTextarea
                    className="compact-textarea xl:col-start-2 xl:row-start-3"
                    label="業務内容"
                    value={projectDescription}
                    disabled
                    rows={1}
                  />
                  <FormInput
                    className="xl:col-start-1 xl:row-start-3"
                    label="事業部名"
                    value={formDepartment}
                    disabled
                  />
                  <FormInput
                    className="xl:col-start-3 xl:row-start-3"
                    label="進捗状況"
                    value={displayWorkRequestStatus(selectedRequest.progressStatus ?? selectedRequest.status)}
                    disabled
                  />
                  <div className="flex items-center justify-self-end gap-2 xl:col-start-4 xl:row-start-3">
                    <Button variant="secondary" onClick={clearForm}>
                      キャンセル
                    </Button>
                    <Button
                      disabled={deliveryDateMutation.isPending || !deadline}
                      onClick={() => deliveryDateMutation.mutate()}
                    >
                      {deliveryDateMutation.isPending ? "更新中..." : "更新"}
                    </Button>
                  </div>
                  {deliveryDateMutation.isError && (
                    <p role="alert" className="text-sm text-red-700 xl:col-span-4">
                      {getErrorMessage(deliveryDateMutation.error)}
                    </p>
                  )}
                </div>
              ) : (
                <EmptyState
                  title="作業依頼が選択されていません"
                  description="一覧から納品希望日を変更する行を選択してください。"
                />
              )
            ) : (
            <>
                {customerMutation.isError && (
                  <p role="alert" className="mb-4 text-sm text-red-700">
                    作業依頼を保存できませんでした。
                  </p>
                )}
                <div className="grid grid-cols-1 gap-2 md:grid-cols-2 xl:grid-cols-4">
                  <FormInput
                    className="xl:col-start-1 xl:row-start-1"
                    label="入力日"
                    type="date"
                    value={
                      createMode
                        ? getJapanDateInput()
                        : toDateInput(
                            selectedRequest?.inputDate ??
                              selectedRequest?.enteredAt ??
                              selectedRequest?.createdAt,
                          )
                    }
                    readOnly
                  />
                  <FormInput
                    className="xl:col-start-2 xl:row-start-1"
                    label="部門担当者"
                    value={departmentContactPerson}
                    readOnly
                  />
                  <FormSelect
                    className="xl:col-start-3 xl:row-start-1"
                    label="納品ファイル形式"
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
                  <FormTextarea
                    className="compact-textarea xl:col-start-4 xl:row-start-1"
                    label="備考欄"
                    rows={1}
                    value={note}
                    onChange={(event) => setNote(event.target.value)}
                  />
                  <FormInput
                    className="xl:col-start-1 xl:row-start-2"
                    label="案件管理番号"
                    disabled={!createMode}
                    placeholder={createMode ? "案件管理番号を入力" : undefined}
                    value={requestCode}
                    onChange={(event) => setRequestCode(event.target.value)}
                  />
                  <FormInput
                    className="xl:col-start-2 xl:row-start-2"
                    label="案件名"
                    required
                    value={projectTitle}
                    onChange={(event) => setProjectTitle(event.target.value)}
                  />
                  <FormInput
                    className="xl:col-start-3 xl:row-start-2"
                    label="納品希望日"
                    type="datetime-local"
                    value={deadline}
                    onChange={(event) => setDeadline(event.target.value)}
                  />
                  <FormTextarea
                    className="compact-textarea xl:col-start-2 xl:row-start-3"
                    label="業務内容"
                    required
                    rows={1}
                    value={projectDescription}
                    onChange={(event) => setProjectDescription(event.target.value)}
                  />
                  <FormInput
                    className="xl:col-start-1 xl:row-start-3"
                    label="事業部名"
                    value={formDepartment}
                    onChange={(event) => setFormDepartment(event.target.value)}
                  />
                  {!createMode && validAtaStatuses.length > 0 ? (
                    <FormSelect
                      className="min-w-0 xl:col-start-3 xl:row-start-3"
                      label="進捗状況"
                      value={customerStatus}
                      onChange={(event) =>
                        setCustomerStatus(event.target.value as RequestStatus)
                      }
                    >
                      {validAtaStatuses.map((item) => (
                        <option key={item} value={item}>
                          {workRequestStatusLabels[item]}
                        </option>
                      ))}
                    </FormSelect>
                  ) : (
                    <FormInput
                      className="xl:col-start-3 xl:row-start-3"
                      label="進捗状況"
                      value={displayWorkRequestStatus(createMode ? "ATA_INPUT" : selectedRequest?.status)}
                      readOnly
                    />
                  )}
                  <div className="flex items-center justify-self-end gap-2 xl:col-start-4 xl:row-start-3">
                    {!createMode && (
                      <Button variant="secondary" onClick={clearForm}>
                        キャンセル
                      </Button>
                    )}
                    {selectedId !== null && createMode && (
                      <Button variant="secondary" onClick={clearForm}>
                        キャンセル
                      </Button>
                    )}
                    <Button
                      disabled={
                        (createMode &&
                          (!requestCode.trim() ||
                            !projectTitle.trim() ||
                            !projectDescription.trim())) ||
                        (!createMode &&
                          (!projectTitle.trim() || !projectDescription.trim())) ||
                        customerMutation.isPending
                      }
                      onClick={() => customerMutation.mutate()}
                    >
                      {customerMutation.isPending
                        ? createMode
                          ? "送信中..."
                          : "更新中..."
                        : createMode
                          ? "依頼を送信"
                          : "更新"}
                    </Button>
                  </div>
                </div>
              </>
              )}
          </div>
        </Card>,
        document.getElementById("work-request-editor-slot")!,
        )}

      {selectedId !== null && (
      <div className={`grid min-w-0 items-start gap-5 pb-24 ${isCompany ? "lg:grid-cols-[40fr_60fr]" : "lg:ml-auto lg:w-[70%] lg:grid-cols-1"}`}>
        {isCompany && (
          <Card className="min-w-0">
            <div className="p-4">
              {selected.isError ? (
                <ErrorState
                  error={selected.error}
                  onRetry={() => void selected.refetch()}
                />
              ) : selectedRequest ? (
                <>
                  <div className="grid gap-3 sm:grid-cols-2">
                    <FormInput
                      label="入力日"
                      type="date"
                      value={companyInputDate || getJapanDateInput()}
                      readOnly
                    />
                    <FormInput
                      label="推定時間"
                      type="number"
                      min="0"
                      step="0.01"
                      required
                      value={estimatedHours}
                      onChange={(event) => {
                        setEstimatedHours(event.target.value);
                        setProcessingValidationError("");
                      }}
                    />
                    <FormSelect
                      label="JP"
                      required
                      value={jp}
                      onChange={(event) => {
                        setJp(event.target.value);
                        setProcessingValidationError("");
                      }}
                    >
                      <option value="">JP担当者を選択</option>
                      {staff.isPending && <option disabled>読み込み中...</option>}
                      {staff.isError && <option disabled>担当者を読み込めません</option>}
                      {staff.data?.filter((item) =>
                        item.staffCategoryCodes.includes("JAPANESE")
                      ).map((item) => (
                        <option key={item.id} value={item.fullName}>
                          {item.fullName}
                        </option>
                      ))}
                    </FormSelect>
                    <FormInput
                      label="実際の作業時間"
                      type="number"
                      min="0"
                      step="0.01"
                      value={actualHours}
                      onChange={(event) => setActualHours(event.target.value)}
                    />
                    <FormSelect
                      label="OP"
                      required
                      value={op}
                      onChange={(event) => {
                        setOp(event.target.value);
                        setProcessingValidationError("");
                      }}
                    >
                      <option value="">OP担当者を選択</option>
                      {staff.isPending && <option disabled>読み込み中...</option>}
                      {staff.isError && <option disabled>担当者を読み込めません</option>}
                      {staff.data?.filter((item) =>
                        item.staffCategoryCodes.includes("TECHNICAL")
                      ).map((item) => (
                        <option key={item.id} value={item.fullName}>
                          {item.fullName}
                        </option>
                      ))}
                    </FormSelect>
                    <FormTextarea
                      className="compact-textarea"
                      label="業務内容"
                      rows={1}
                      value={processingContent}
                      onChange={(event) => setProcessingContent(event.target.value)}
                    />
                    <FormSelect
                      label="進捗状況"
                      value={processingStatus}
                      onChange={(event) =>
                        setProcessingStatus(event.target.value as RequestStatus)
                      }
                    >
                      {validDtpStatuses(selectedRequest.status).length === 0 && (
                        <option value={selectedRequest.status}>ATA側の更新待ち</option>
                      )}
                      {validDtpStatuses(selectedRequest.status).map((item) => (
                        <option key={item} value={item}>
                          {workRequestStatusLabels[item]}
                        </option>
                      ))}
                    </FormSelect>
                    <div className="flex items-center justify-end gap-2">
                      <Button variant="secondary" onClick={clearForm}>
                        キャンセル
                      </Button>
                      <Button
                        disabled={
                          processingMutation.isPending ||
                          selectedRequest.status === "DTP_DELIVERED"
                        }
                        onClick={() => {
                          if (!jp.trim() || !op.trim() || estimatedHours.trim() === "") {
                            setProcessingValidationError("JP、OP、推定時間を入力してください");
                            return;
                          }
                          setProcessingValidationError("");
                          processingMutation.mutate();
                        }}
                      >
                        <Check size={15} />
                        {processingMutation.isPending ? "更新中..." : "更新"}
                      </Button>
                    </div>
                  </div>
                  {(processingMutation.isError || processingValidationError) && (
                    <p role="alert" className="mt-4 text-sm text-red-700">
                      {processingValidationError || "作業依頼を更新できませんでした。"}
                    </p>
                  )}
                </>
              ) : (
                <EmptyState
                  title="作業依頼が選択されていません"
                  description="一覧から更新する行を選択してください。"
                />
              )}
            </div>
          </Card>
        )}
        <Card className="min-w-0">
          <div className="max-h-[520px] pb-4">
            {selectedId === null ? (
              <EmptyState
                title="作業依頼が選択されていません"
                description="一覧から行を選択すると更新履歴が表示されます。"
              />
            ) : history.isPending || events.isPending ? (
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
                  <div className="max-h-[340px] overflow-y-auto">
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
              <EmptyState
                title="更新履歴がありません"
                description="作業依頼の履歴がここに表示されます。"
              />
            )}
          </div>
        </Card>
      </div>
      )}
    </>
  );
}

