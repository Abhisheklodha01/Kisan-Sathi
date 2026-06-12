import axios, { isAxiosError } from "axios";
import type { ApiResponse } from "../types/api";
import type { Farm, FarmCrop, FarmSoil } from "../types/farm";
import { buildApiHeaders } from "../utils/request-auth";
import { kisansathiApiBaseUrl } from "./api-base";

async function farmRequest<T>(
  path: string,
  params?: Record<string, string>,
): Promise<T> {
  try {
    const response = await axios.get<ApiResponse<T>>(
      `${kisansathiApiBaseUrl}${path}`,
      {
        params,
        headers: buildApiHeaders(),
      },
    );

    const payload = response.data;
    if (payload.code !== 200 || payload.data === null) {
      throw new Error(payload.message || "Farm service returned an error");
    }

    return payload.data;
  } catch (error) {
    if (isAxiosError(error)) {
      const status = error.response?.status ?? "unknown";
      const body =
        typeof error.response?.data === "string"
          ? error.response.data
          : JSON.stringify(error.response?.data ?? {});
      throw new Error(
        `Farm service request failed (${status}): ${body || error.message}`,
      );
    }
    throw error;
  }
}

export async function getFarmsByUser(userId: number): Promise<Farm[]> {
  return farmRequest<Farm[]>(`/farms/get-farms-by-user/${userId}`);
}

export async function getFarmById(farmId: number): Promise<Farm> {
  return farmRequest<Farm>(`/farms/get-farm/${farmId}`);
}

export async function getCurrentCropByFarm(
  farmId: number,
): Promise<FarmCrop | null> {
  try {
    return await farmRequest<FarmCrop>(
      `/farm-crops/get-current-crop-by-farm/${farmId}`,
    );
  } catch {
    return null;
  }
}

export async function getSoilByFarm(farmId: number): Promise<FarmSoil | null> {
  try {
    return await farmRequest<FarmSoil>(
      `/farm-soil/get-soil-by-farm/${farmId}`,
    );
  } catch {
    return null;
  }
}

export type Village = {
  id: number;
  villageName: string;
  taluka: string;
  district: string;
  state: string;
  latitude: number;
  longitude: number;
};

export async function searchVillages(villageName: string): Promise<Village[]> {
  return farmRequest<Village[]>("/villages/search", { villageName });
}

export async function resolveVillageIdForFarm(farm: Farm): Promise<number | null> {
  const villages = await searchVillages(farm.villageName);
  if (villages.length === 0) return null;

  const exact = villages.find(
    (village) =>
      village.villageName.toLowerCase() === farm.villageName.toLowerCase() &&
      village.district.toLowerCase() === farm.district.toLowerCase() &&
      village.state.toLowerCase() === farm.state.toLowerCase(),
  );

  return (exact ?? villages[0]).id;
}
