import { tool } from "@openai/agents";
import { z } from "zod";
import {
  getFarmById,
  resolveVillageIdForFarm,
} from "../clients/farm-service";
import { getWeatherForecast } from "../clients/utility-service";

export const getFarmWeatherForecastTool = tool({
  name: "get_farm_weather_forecast",
  description:
    "Fetch the 7-day weather forecast for the village linked to a farm.",
  parameters: z.object({
    farmId: z.number().int().positive().describe("The farm ID"),
  }),
  execute: async ({ farmId }) => {
    const farm = await getFarmById(farmId);
    const villageId = await resolveVillageIdForFarm(farm);
    if (!villageId) {
      return `Could not resolve village for farm ${farm.farmName} (${farm.villageName}). Weather data may not be available yet.`;
    }

    const forecast = await getWeatherForecast(villageId);
    if (forecast.length === 0) {
      return `No weather forecast found for ${farm.villageName}. Ask the farmer to run weather sync or try again later.`;
    }

    return JSON.stringify(
      {
        farmName: farm.farmName,
        village: farm.villageName,
        district: farm.district,
        state: farm.state,
        forecast,
      },
      null,
      2,
    );
  },
});

export const getVillageWeatherForecastTool = tool({
  name: "get_village_weather_forecast",
  description:
    "Fetch weather forecast when village id is already known.",
  parameters: z.object({
    villageId: z.number().int().positive().describe("Village master ID"),
  }),
  execute: async ({ villageId }) => {
    const forecast = await getWeatherForecast(villageId);
    return forecast.length > 0
      ? JSON.stringify(forecast, null, 2)
      : "No weather forecast available for this village.";
  },
});

export const weatherDataTools = [
  getFarmWeatherForecastTool,
  getVillageWeatherForecastTool,
];
