import type { RequestStatus } from "@/types/api";

export const workRequestStatusLabels: Record<RequestStatus, string> = {
  ATA_INPUT: "受付済み",
  ATA_CORRECTING: "差し戻し",
  ATA_INTERNAL_1: "内校１",
  ATA_INTERNAL_2: "内校２",
  ATA_INTERNAL_3: "内校３",
  ATA_INTERNAL_4: "内校４",
  ATA_COMPLETED: "完了",
  DTP_RECEIVED_PENDING: "受注済み",
  DTP_IN_PROGRESS: "対応中",
  DTP_DELIVERED: "納品済み",
};

const legacyStatusLabels: Record<string, string> = {
  SUBMITTED: "受付済み",
  ACCEPTED: "受注済み",
  IN_PROGRESS: "対応中",
  REVIEWING: "確認中",
  DELIVERED: "納品済み",
  REVISION_REQUESTED: "差し戻し",
  COMPLETED: "完了",
  CANCELLED: "キャンセル",
};

const legacyStatusMap: Record<string, RequestStatus> = {
  SUBMITTED: "ATA_INPUT",
  ACCEPTED: "DTP_RECEIVED_PENDING",
  IN_PROGRESS: "DTP_IN_PROGRESS",
  REVIEWING: "ATA_CORRECTING",
  DELIVERED: "DTP_DELIVERED",
  REVISION_REQUESTED: "ATA_CORRECTING",
  COMPLETED: "ATA_COMPLETED",
};

export function displayWorkRequestStatus(status: string | null | undefined) {
  if (!status) return "";
  const mappedStatus = legacyStatusMap[status];
  if (mappedStatus) return workRequestStatusLabels[mappedStatus];
  if (Object.prototype.hasOwnProperty.call(workRequestStatusLabels, status)) {
    return workRequestStatusLabels[status as RequestStatus];
  }
  return legacyStatusLabels[status] ?? status;
}
