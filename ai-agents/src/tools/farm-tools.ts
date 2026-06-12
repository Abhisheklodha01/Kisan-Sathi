import { tool } from "@openai/agents";
import { z } from "zod";
import {
  getCurrentCropByFarm,
  getFarmById,
  getFarmsByUser,
  getSoilByFarm,
} from "../clients/farm-service";
import type { AgentContext } from "../types/agent-context";

export const getUserFarmsTool = tool({
  name: "get_user_farms",
  description:
    "Fetch all farms registered for the logged-in farmer. Use this when you need to list farms or find a farm ID.",
  parameters: z.object({}),
  execute: async (_input, runContext) => {
    if (!runContext) {
      throw new Error("Missing agent run context");
    }
    const ctx = runContext.context as AgentContext;
    const farms = await getFarmsByUser(ctx.userId);
    return JSON.stringify(farms, null, 2);
  },
});

export const getFarmDetailsTool = tool({
  name: "get_farm_details",
  description:
    "Fetch profile details for a specific farm (location, area, village, preferred language).",
  parameters: z.object({
    farmId: z.number().int().positive().describe("The farm ID"),
  }),
  execute: async ({ farmId }) => {
    const farm = await getFarmById(farmId);
    return JSON.stringify(farm, null, 2);
  },
});

export const getFarmCropTool = tool({
  name: "get_farm_current_crop",
  description:
    "Fetch the current crop for a farm including season, sowing month, and water source.",
  parameters: z.object({
    farmId: z.number().int().positive().describe("The farm ID"),
  }),
  execute: async ({ farmId }) => {
    const crop = await getCurrentCropByFarm(farmId);
    return crop
      ? JSON.stringify(crop, null, 2)
      : "No current crop recorded for this farm.";
  },
});

export const getFarmSoilTool = tool({
  name: "get_farm_soil",
  description:
    "Fetch soil details for a farm including color, type, waterlogging, and last fertilizer used.",
  parameters: z.object({
    farmId: z.number().int().positive().describe("The farm ID"),
  }),
  execute: async ({ farmId }) => {
    const soil = await getSoilByFarm(farmId);
    return soil
      ? JSON.stringify(soil, null, 2)
      : "No soil record found for this farm.";
  },
});

export const farmDataTools = [
  getUserFarmsTool,
  getFarmDetailsTool,
  getFarmCropTool,
  getFarmSoilTool,
];
