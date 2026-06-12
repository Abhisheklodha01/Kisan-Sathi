import axios, { isAxiosError } from "axios";
import type { ApiResponse } from "../types/api";

const utilityServiceBaseUrl =
  process.env.UTILITY_SERVICE_URL ?? "http://localhost:8082/api/v1";

export type WeatherReport = {
  id: number;
  villageId: number;
  reportDate: string;
  weatherCode: number;
  weatherDescription: string;
  temperatureMax?: number;
  temperatureMin?: number;
  precipitationSum?: number;
  precipitationProbabilityMax?: number;
  currentTemperature?: number;
  currentHumidity?: number;
  currentWindSpeed?: number;
  currentPrecipitation?: number;
};

export type MarketPrice = {
  id: number;
  state: string;
  district: string;
  marketName: string;
  commodity: string;
  variety?: string;
  modalPrice?: number;
  minPrice?: number;
  maxPrice?: number;
  priceDate?: string;
};

async function utilityRequest<T>(path: string, params?: Record<string, unknown>): Promise<T> {
  try {
    const response = await axios.get<ApiResponse<T>>(`${utilityServiceBaseUrl}${path}`, {
      params,
      headers: { Accept: "application/json" },
    });

    const payload = response.data;
    if (payload.code !== 200 || payload.data === null) {
      throw new Error(payload.message || "Utility service returned an error");
    }

    return payload.data;
  } catch (error) {
    if (isAxiosError(error)) {
      const status = error.response?.status ?? "unknown";
      throw new Error(
        `Utility service request failed (${status}): ${error.message}`,
      );
    }
    throw error;
  }
}

export async function getWeatherForecast(villageId: number): Promise<WeatherReport[]> {
  return utilityRequest<WeatherReport[]>(`/weather/village/${villageId}/forecast`);
}

export async function getLatestMarketPrices(params: {
  state?: string;
  district?: string;
  commodity?: string;
}): Promise<MarketPrice[]> {
  return utilityRequest<MarketPrice[]>("/market-prices/latest", params);
}

export async function getMarketPricesByCommodity(
  commodity: string,
): Promise<MarketPrice[]> {
  return utilityRequest<MarketPrice[]>(`/market-prices/by-commodity/${encodeURIComponent(commodity)}`);
}

export async function getMarketPricesByDistrict(
  district: string,
): Promise<MarketPrice[]> {
  return utilityRequest<MarketPrice[]>(`/market-prices/by-district/${encodeURIComponent(district)}`);
}
