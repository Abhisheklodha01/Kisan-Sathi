import { apiClient } from "./client";
import type {
  AdminCropRevenueSummary,
  AdminDashboard,
  AdminFarmCropSummary,
  AdminFarmSummary,
  AdminMarketPriceSummary,
  AdminMarketSummary,
  AdminUserSummary,
  AdminVillageSummary,
  AdminWeatherReportSummary,
  ApiResponse,
} from "../types/api";

const PAGE_SIZE = 100;

type ListParams = { limit?: number; offset?: number };

async function fetchList<T>(path: string, params?: ListParams & { role?: string }): Promise<T[]> {
  const { data } = await apiClient.get<ApiResponse<T[]>>(path, {
    params: { limit: PAGE_SIZE, ...params },
  });
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function getAdminDashboard(limit = 10): Promise<AdminDashboard> {
  const { data } = await apiClient.get<ApiResponse<AdminDashboard>>(
    "/admin/dashboard",
    { params: { limit } },
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export function getAdminUsers(role?: string, params?: ListParams) {
  return fetchList<AdminUserSummary>("/admin/users", { role, ...params });
}

export function getAdminFarms(params?: ListParams) {
  return fetchList<AdminFarmSummary>("/admin/farms", params);
}

export function getAdminVillages(params?: ListParams) {
  return fetchList<AdminVillageSummary>("/admin/villages", params);
}

export function getAdminMarkets(params?: ListParams) {
  return fetchList<AdminMarketSummary>("/admin/markets", params);
}

export function getAdminFarmCrops(params?: ListParams) {
  return fetchList<AdminFarmCropSummary>("/admin/farm-crops", params);
}

export function getAdminMarketPrices(params?: ListParams) {
  return fetchList<AdminMarketPriceSummary>("/admin/market-prices", params);
}

export function getAdminWeatherReports(params?: ListParams) {
  return fetchList<AdminWeatherReportSummary>("/admin/weather-reports", params);
}

export function getAdminCropRevenue(params?: ListParams) {
  return fetchList<AdminCropRevenueSummary>("/admin/crop-revenue", params);
}

export { PAGE_SIZE };
