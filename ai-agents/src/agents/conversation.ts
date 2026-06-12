import { Agent } from "@openai/agents";
import { z } from "zod";
import { farmAdvisorAgent } from "./farm-advisor";
import { marketAdvisorAgent } from "./market-advisor";
import { weatherAdvisorAgent } from "./weather-advisor";
import { buildConversationInstructions } from "../prompts/conversation";
import { getUserFarmsTool } from "../tools/farm-tools";
import type { AgentContext } from "../types/agent-context";

const farmAdvisorTool = farmAdvisorAgent.asTool({
  toolName: "farm_advisor",
  toolDescription:
    "Consult the farm specialist for crop, soil, fertilizer, irrigation, season advice, and detailed farm data.",
  parameters: z.object({
    input: z.string().describe("The farmer's question with any relevant context"),
    farmId: z
      .number()
      .int()
      .positive()
      .optional()
      .describe("Farm ID when the question is about a specific farm"),
  }),
  inputBuilder: ({ params }) => {
    const parts: string[] = [];
    if (params.farmId) {
      parts.push(`Farm ID: ${params.farmId}`);
    }
    parts.push(`Question: ${params.input}`);
    return parts.join("\n\n");
  },
});

const marketAdvisorTool = marketAdvisorAgent.asTool({
  toolName: "market_advisor",
  toolDescription:
    "Consult the market specialist for mandi prices, crop selling timing, and price comparisons.",
  parameters: z.object({
    input: z.string().describe("The farmer's market or price question"),
    farmId: z
      .number()
      .int()
      .positive()
      .optional()
      .describe("Farm ID when prices should be localized to the farm district"),
    commodity: z
      .string()
      .optional()
      .describe("Commodity or crop name if known"),
  }),
  inputBuilder: ({ params }) => {
    const parts: string[] = [];
    if (params.farmId) parts.push(`Farm ID: ${params.farmId}`);
    if (params.commodity) parts.push(`Commodity: ${params.commodity}`);
    parts.push(`Question: ${params.input}`);
    return parts.join("\n\n");
  },
});

const weatherAdvisorTool = weatherAdvisorAgent.asTool({
  toolName: "weather_advisor",
  toolDescription:
    "Consult the weather specialist for 7-day forecast and rain/irrigation planning.",
  parameters: z.object({
    input: z.string().describe("The farmer's weather question"),
    farmId: z
      .number()
      .int()
      .positive()
      .optional()
      .describe("Farm ID when forecast should be for the farm village"),
  }),
  inputBuilder: ({ params }) => {
    const parts: string[] = [];
    if (params.farmId) parts.push(`Farm ID: ${params.farmId}`);
    parts.push(`Question: ${params.input}`);
    return parts.join("\n\n");
  },
});

export function createConversationAgent(
  context: AgentContext,
): Agent<AgentContext> {
  return new Agent<AgentContext>({
    name: "Kisansathi",
    model: process.env.OPENROUTER_MODEL ?? "openai/gpt-4o-mini",
    instructions: buildConversationInstructions(context),
    tools: [getUserFarmsTool, farmAdvisorTool, marketAdvisorTool, weatherAdvisorTool],
  });
}
