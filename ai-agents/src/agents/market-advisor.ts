import { Agent } from "@openai/agents";
import { MARKET_ADVISOR_INSTRUCTIONS } from "../prompts/market-advisor";
import { marketDataTools } from "../tools/market-tools";
import type { AgentContext } from "../types/agent-context";

export const marketAdvisorAgent = new Agent<AgentContext>({
  name: "Market Advisor",
  model: process.env.OPENROUTER_MODEL ?? "openai/gpt-4o-mini",
  instructions: MARKET_ADVISOR_INSTRUCTIONS,
  tools: marketDataTools,
});
