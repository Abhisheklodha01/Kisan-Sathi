import { apiClient } from "./client";
import type { ApiResponse, SyncJobResponse } from "../types/api";

export type SyncJobType = "weather" | "data-gov" | "village-geocoding";

const SYNC_PATHS: Record<SyncJobType, string> = {
  weather: "/admin/sync/weather",
  "data-gov": "/admin/sync/data-gov",
  "village-geocoding": "/admin/sync/village-geocoding",
};

export async function triggerSyncJob(job: SyncJobType): Promise<SyncJobResponse> {
  const { data } = await apiClient.post<ApiResponse<SyncJobResponse>>(
    SYNC_PATHS[job],
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}
