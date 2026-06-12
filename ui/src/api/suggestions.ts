import { apiClient } from "./client";
import type { ApiResponse } from "../types/api";

export type SuggestionOption = {
  value: string;
  label: string;
  subtitle?: string;
};

export async function fetchSuggestions(params: {
  type: "state" | "district" | "taluka" | "commodity" | "crop" | "market" | "mandi" | "village";
  q: string;
  state?: string;
  district?: string;
  limit?: number;
}): Promise<SuggestionOption[]> {
  const { data } = await apiClient.get<ApiResponse<SuggestionOption[]>>(
    "/suggestions",
    { params },
  );
  return data.data ?? [];
}
