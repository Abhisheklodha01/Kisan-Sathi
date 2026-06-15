import { apiClient } from "./client";
import type {
  ApiResponse,
  Farm,
  FarmCrop,
  FarmSoil,
  Season,
  SoilColor,
  Village,
  WaterSource,
} from "../types/api";

export async function getFarmsByUser(userId: number): Promise<Farm[]> {
  const { data } = await apiClient.get<ApiResponse<Farm[]>>(
    `/farms/get-farms-by-user/${userId}`,
  );
  return data.data ?? [];
}

export async function getFarm(id: number): Promise<Farm> {
  const { data } = await apiClient.get<ApiResponse<Farm>>(
    `/farms/get-farm/${id}`,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function createFarm(payload: {
  userId: number;
  farmName: string;
  villageName: string;
  taluka: string;
  district: string;
  state: string;
  latitude?: string;
  longitude?: string;
  areaAcres: string;
  preferredLanguage: string;
}): Promise<Farm> {
  const { data } = await apiClient.post<ApiResponse<Farm>>(
    "/farms/create-farm",
    payload,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function updateFarm(
  id: number,
  payload: Partial<Omit<Farm, "id" | "userId" | "createdAt" | "updatedAt">>,
): Promise<Farm> {
  const { data } = await apiClient.put<ApiResponse<Farm>>(
    `/farms/update-farm/${id}`,
    payload,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function deleteFarm(id: number): Promise<void> {
  await apiClient.delete(`/farms/delete-farm/${id}`);
}

export async function getCurrentCrop(farmId: number): Promise<FarmCrop | null> {
  try {
    const { data } = await apiClient.get<ApiResponse<FarmCrop>>(
      `/farm-crops/get-current-crop-by-farm/${farmId}`,
    );
    return data.data;
  } catch {
    return null;
  }
}

export async function createCrop(payload: {
  farmId: number;
  cropName: string;
  season: Season;
  sowingMonth: string;
  waterSource: WaterSource;
}): Promise<FarmCrop> {
  const { data } = await apiClient.post<ApiResponse<FarmCrop>>(
    "/farm-crops/create-farm-crop",
    payload,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function updateCrop(
  id: number,
  payload: {
    cropName?: string;
    season?: Season;
    sowingMonth?: string;
    waterSource?: WaterSource;
  },
): Promise<FarmCrop> {
  const { data } = await apiClient.put<ApiResponse<FarmCrop>>(
    `/farm-crops/update-crop/${id}`,
    payload,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function getSoilByFarm(farmId: number): Promise<FarmSoil | null> {
  try {
    const { data } = await apiClient.get<ApiResponse<FarmSoil>>(
      `/farm-soil/get-soil-by-farm/${farmId}`,
    );
    return data.data;
  } catch {
    return null;
  }
}

export async function createSoil(payload: {
  farmId: number;
  soilColor: SoilColor;
  getsWaterlogged: boolean;
  lastFertilizerUsed: string;
}): Promise<FarmSoil> {
  const { data } = await apiClient.post<ApiResponse<FarmSoil>>(
    "/farm-soil/create-farm-soil",
    payload,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function updateSoil(
  id: number,
  payload: {
    soilColor?: SoilColor;
    getsWaterlogged?: boolean;
    lastFertilizerUsed?: string;
  },
): Promise<FarmSoil> {
  const { data } = await apiClient.put<ApiResponse<FarmSoil>>(
    `/farm-soil/update-soil/${id}`,
    payload,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function searchVillages(name: string): Promise<Village[]> {
  const { data } = await apiClient.get<ApiResponse<Village[]>>(
    "/villages/search",
    { params: { villageName: name } },
  );
  return data.data ?? [];
}
