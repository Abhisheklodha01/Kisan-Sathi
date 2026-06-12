import { apiClient } from "./client";
import type { ApiResponse, WeatherReport } from "../types/api";

export async function getWeatherForecast(villageId: number): Promise<WeatherReport[]> {
  const { data } = await apiClient.get<ApiResponse<WeatherReport[]>>(
    `/weather/village/${villageId}/forecast`,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}

export async function getTodayWeather(villageId: number): Promise<WeatherReport> {
  const { data } = await apiClient.get<ApiResponse<WeatherReport>>(
    `/weather/village/${villageId}/today`,
  );
  if (!data.data) throw new Error(data.message);
  return data.data;
}
