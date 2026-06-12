import { Agent } from "@openai/agents";
import { FARM_ADVISOR_INSTRUCTIONS } from "../prompts/farm-advisor";
import { farmDataTools } from "../tools/farm-tools";
import type { AgentContext } from "../types/agent-context";

export const farmAdvisorAgent = new Agent<AgentContext>({
  name: "Farm Advisor",
  model: process.env.OPENROUTER_MODEL ?? "openai/gpt-4o-mini",
  instructions: FARM_ADVISOR_INSTRUCTIONS,
  tools: farmDataTools,
});
