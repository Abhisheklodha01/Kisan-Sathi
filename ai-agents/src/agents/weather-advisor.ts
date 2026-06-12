import { Agent } from "@openai/agents";
import { WEATHER_ADVISOR_INSTRUCTIONS } from "../prompts/weather-advisor";
import { weatherDataTools } from "../tools/weather-tools";
import type { AgentContext } from "../types/agent-context";

export const weatherAdvisorAgent = new Agent<AgentContext>({
  name: "Weather Advisor",
  model: process.env.OPENROUTER_MODEL ?? "openai/gpt-4o-mini",
  instructions: WEATHER_ADVISOR_INSTRUCTIONS,
  tools: weatherDataTools,
});
