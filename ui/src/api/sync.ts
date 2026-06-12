import { apiClient } from "./client";
import type { ApiResponse, SyncJobResponse } from "../types/api";

export type SyncJobType = "weather" | "data-gov";

const SYNC_PATHS: Record<SyncJobType, string> = {
  weather: "/admin/sync/weather",
  "data-gov": "/admin/sync/data-gov",
};

export async function triggerSyncJob(job: SyncJobType): Promise<SyncJobResponse> {
  const { data } = await apiClient.post<ApiResponse<SyncJobResponse>>(
    SYNC_PATHS[job],
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function stopSyncJob(job?: SyncJobType): Promise<SyncJobResponse> {
  const { data } = await apiClient.post<ApiResponse<SyncJobResponse>>(
    "/admin/sync/stop",
    job ? { job } : {},
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function stopAllSyncJobs(): Promise<SyncJobResponse> {
  return stopSyncJob();
}

export async function getRunningSyncJobs(): Promise<string[]> {
  const { data } = await apiClient.get<ApiResponse<string[]>>("/admin/sync/status");
  if (!data.data) throw new Error(data.message);
  return data.data;
}
