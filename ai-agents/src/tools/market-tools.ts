import { tool } from "@openai/agents";
import { z } from "zod";
import { getFarmById } from "../clients/farm-service";
import {
  getLatestMarketPrices,
  getMarketPricesByCommodity,
  getMarketPricesByDistrict,
} from "../clients/utility-service";

export const getLatestMandiPricesTool = tool({
  name: "get_latest_mandi_prices",
  description:
    "Fetch latest mandi/market prices filtered by state, district, and/or commodity.",
  parameters: z.object({
    state: z.string().optional().describe("State name"),
    district: z.string().optional().describe("District name"),
    commodity: z.string().optional().describe("Crop or commodity name"),
  }),
  execute: async ({ state, district, commodity }) => {
    const prices = await getLatestMarketPrices({ state, district, commodity });
    return prices.length > 0
      ? JSON.stringify(prices.slice(0, 20), null, 2)
      : "No latest market prices found for the given filters.";
  },
});

export const getCommodityPricesTool = tool({
  name: "get_commodity_prices",
  description: "Fetch recent market prices for a commodity across mandis.",
  parameters: z.object({
    commodity: z.string().describe("Commodity or crop name, e.g. Wheat, Onion"),
  }),
  execute: async ({ commodity }) => {
    const prices = await getMarketPricesByCommodity(commodity);
    return prices.length > 0
      ? JSON.stringify(prices.slice(0, 20), null, 2)
      : `No market prices found for commodity: ${commodity}`;
  },
});

export const getFarmDistrictPricesTool = tool({
  name: "get_farm_district_prices",
  description:
    "Fetch latest mandi prices in the same district as a specific farm.",
  parameters: z.object({
    farmId: z.number().int().positive().describe("The farm ID"),
  }),
  execute: async ({ farmId }) => {
    const farm = await getFarmById(farmId);
    const prices = await getMarketPricesByDistrict(farm.district);
    return prices.length > 0
      ? JSON.stringify(
          {
            farmName: farm.farmName,
            district: farm.district,
            prices: prices.slice(0, 20),
          },
          null,
          2,
        )
      : `No market prices found for district: ${farm.district}`;
  },
});

export const marketDataTools = [
  getLatestMandiPricesTool,
  getCommodityPricesTool,
  getFarmDistrictPricesTool,
];
