import OpenAI from "openai";
import { setTracingDisabled } from "@openai/agents";
import {
  setDefaultOpenAIClient,
  setOpenAIAPI,
} from "@openai/agents-openai";

let configured = false;

function getOpenRouterApiKey(): string {
  const key =
    process.env.OPEN_ROUTER_KEY ?? process.env.OPENROUTER_API_KEY;
  if (!key) {
    throw new Error(
      "OPEN_ROUTER_KEY is not set in the .env file",
    );
  }
  return key;
}

export function configureOpenRouter(): void {
  if (configured) {
    return;
  }

  const client = new OpenAI({
    baseURL:
      process.env.OPENROUTER_BASE_URL ??
      "https://openrouter.ai/api/v1",
    apiKey: getOpenRouterApiKey(),
    defaultHeaders: {
      "HTTP-Referer": "https://kisansathi.local",
      "X-Title": "Kisansathi Farm Advisor",
    },
  });

  setDefaultOpenAIClient(client);
  setOpenAIAPI("chat_completions");
  setTracingDisabled(true);
  configured = true;
}
