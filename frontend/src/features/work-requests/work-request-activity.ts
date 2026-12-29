import type { WorkRequestEvent, WorkRequestHistory } from "@/types/api";

export type WorkRequestActivity = {
  id: string;
  actorName: string;
  role: "CUSTOMER" | "STAFF";
  actionType: string;
  time: string;
  inputDate: string | null;
  desiredDeliveryDate: string | null;
  assignee: string;
  jp: string | null;
  op: string | null;
  status: string | null;
  estimated: number | null;
  actual: number | null;
};

export function sumWorkRequestActivityHours(activities: WorkRequestActivity[]) {
  const chronological = [...activities].sort(
    (a, b) => new Date(a.time).getTime() - new Date(b.time).getTime(),
  );
  let estimated = 0;
  let actual = 0;
  let hasInitialDtpEstimate = false;

  for (const activity of chronological) {
    const isInitialDtpEstimate = activity.status === "DTP_RECEIVED_PENDING"
      && activity.role !== "CUSTOMER"
      && !hasInitialDtpEstimate;
    const isCustomerRevision = activity.role === "CUSTOMER"
      && (activity.actionType === "UPDATE" || activity.actionType === "CREATE")
      && hasInitialDtpEstimate;

    if ((isInitialDtpEstimate || isCustomerRevision)
        && activity.estimated != null
        && Number.isFinite(activity.estimated)) {
      estimated += activity.estimated;
      if (isInitialDtpEstimate) hasInitialDtpEstimate = true;
    }
    if (activity.actual != null && Number.isFinite(activity.actual)) {
      actual += activity.actual;
    }
  }

  return { estimated, actual };
}

export function buildWorkRequestActivityFeed(
  selectedId: number | null,
  history: WorkRequestHistory[] | undefined,
  events: WorkRequestEvent[] | undefined,
  isCompany: boolean,
): WorkRequestActivity[] {
  if (!selectedId) return [];
  const items = new Map<string, WorkRequestActivity>();

  for (const item of history ?? []) {
    if (!isCompany && item.actorRole === "CUSTOMER" && item.actionType === "UPDATE") {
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
      null;
    items.set(`history-${item.id}`, {
      id: `history-${item.id}`,
      actorName: item.actorName ?? "システム",
      role: item.actorRole,
      actionType: item.actionType,
      time: item.createdAt,
      inputDate: item.inputDate,
      desiredDeliveryDate: item.desiredDeliveryDate,
      assignee: item.assigneeName ?? item.actorName ?? "未割当",
      jp: jpChange == null ? null : String(jpChange),
      op: opChange == null ? null : String(opChange),
      status: statusChange == null ? null : String(statusChange),
      estimated: estimatedNumber,
      actual: actualNumber,
    });
  }

  for (const event of events ?? []) {
    if (!["CREATED", "REVISION_UPDATED", "PROCESSING_UPDATED", "ACCEPTED", "REVISION_REQUESTED"].includes(event.eventType)) continue;
    const role = event.actorRole === "CUSTOMER" ? "CUSTOMER" : "STAFF";
    if (!isCompany && role === "CUSTOMER" &&
        (event.eventType === "CREATED" || event.eventType === "REVISION_UPDATED")) {
      continue;
    }
    const duplicate = Array.from(items.values()).some((item) =>
      item.actorName === (event.actorName ?? "システム") &&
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
    const inputDate = nested(payload.inputDate ?? changes.inputDate);
    const desiredDeliveryDate = nested(
      payload.desiredDeliveryDate ??
      payload.desiredDeliveryDatetime ??
      payload.deadline ??
      changes.desiredDeliveryDate ??
      changes.desiredDeliveryDatetime ??
      changes.deadline,
    );
    items.set(`event-${event.id}`, {
      id: `event-${event.id}`,
      actorName: event.actorName ?? "システム",
      role,
      actionType: event.eventType === "CREATED" ? "CREATE" :
        event.eventType === "REVISION_UPDATED" ? "UPDATE" :
        event.eventType === "PROCESSING_UPDATED" ? "PROCESS_UPDATE" : "STATUS_UPDATE",
      time: event.createdAt,
      inputDate: inputDate == null ? null : String(inputDate),
      desiredDeliveryDate: desiredDeliveryDate == null ? null : String(desiredDeliveryDate),
      assignee: event.actorName ?? "未割当",
      jp: jp == null ? null : String(jp),
      op: op == null ? null : String(op),
      status: status == null ? null : String(status),
      estimated: typeof estimated === "number" ? estimated :
        typeof estimated === "string" && estimated.trim() ? Number(estimated) : null,
      actual: typeof actual === "number" ? actual :
        typeof actual === "string" && actual.trim() ? Number(actual) : null,
    });
  }

  const chronological = Array.from(items.values()).sort(
    (a, b) => new Date(a.time).getTime() - new Date(b.time).getTime(),
  );
  let inheritedJp: string | null = null;
  let inheritedOp: string | null = null;
  const resolved = chronological.map((item) => {
    const isCustomerActivity =
      item.role === "CUSTOMER" &&
      (item.status === "ATA_CORRECTING" || item.status?.startsWith("ATA_INTERNAL_"));
    if (!isCustomerActivity && item.jp != null) inheritedJp = item.jp;
    if (!isCustomerActivity && item.op != null) inheritedOp = item.op;
    return {
      ...item,
      jp: isCustomerActivity ? null : (item.jp ?? inheritedJp),
      op: isCustomerActivity ? null : (item.op ?? inheritedOp),
    };
  });

  return resolved.sort((a, b) =>
    new Date(b.time).getTime() - new Date(a.time).getTime());
}
