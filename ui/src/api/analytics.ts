import { apiClient } from "./client";
import type { AnalyticsDashboard, ApiResponse } from "../types/api";

function serializeParams(params: Record<string, unknown>): string {
  const search = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value == null) continue;
    if (Array.isArray(value)) {
      value.forEach((item) => {
        if (item != null && item !== "") search.append(key, String(item));
      });
      continue;
    }
    search.append(key, String(value));
  }
  return search.toString();
}

export async function getPublicDashboard(params?: {
  state?: string;
  district?: string;
  trendDays?: number;
}): Promise<AnalyticsDashboard> {
  const { data } = await apiClient.get<ApiResponse<AnalyticsDashboard>>(
    "/analytics/public/dashboard",
    { params, paramsSerializer: { serialize: serializeParams } },
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function getUserDashboard(params: {
  state?: string;
  district?: string;
  crops?: string[];
  trendDays?: number;
}): Promise<AnalyticsDashboard> {
  const { data } = await apiClient.get<ApiResponse<AnalyticsDashboard>>(
    "/analytics/user/dashboard",
    { params, paramsSerializer: { serialize: serializeParams } },
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}
