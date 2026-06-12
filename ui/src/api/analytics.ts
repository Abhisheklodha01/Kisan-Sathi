import { apiClient } from "./client";
import type { AnalyticsDashboard, ApiResponse } from "../types/api";

export async function getPublicDashboard(params?: {
  state?: string;
  district?: string;
  trendDays?: number;
}): Promise<AnalyticsDashboard> {
  const { data } = await apiClient.get<ApiResponse<AnalyticsDashboard>>(
    "/analytics/public/dashboard",
    { params },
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
    { params },
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}
