import { run } from "@openai/agents";
import { createConversationAgent } from "../agents/conversation";
import { getFarmById, getFarmsByUser } from "../clients/farm-service";
import type { AgentContext } from "../types/agent-context";
import type { ChatRequest, ChatResponseData } from "../types/chat";
import { formatReply } from "../utils/format-reply";
import { getOrCreateSession } from "./session-store";

type ChatServiceInput = ChatRequest & {
  userId: number;
  userEmail?: string;
  userRole?: string;
};

export async function handleChat(
  input: ChatServiceInput,
): Promise<ChatResponseData> {
  const { conversationId, session } = getOrCreateSession(
    input.conversationId,
  );

  const farms = await getFarmsByUser(input.userId);

  let preferredLanguage: string | undefined;
  if (input.farmId) {
    const farm = farms.find((f) => f.id === input.farmId);
    if (farm) {
      preferredLanguage = farm.preferredLanguage;
    } else {
      try {
        const fetched = await getFarmById(input.farmId);
        preferredLanguage = fetched.preferredLanguage;
      } catch {
        // optional
      }
    }
  } else if (farms.length === 1) {
    preferredLanguage = farms[0].preferredLanguage;
  }

  const context: AgentContext = {
    userId: input.userId,
    userEmail: input.userEmail,
    userRole: input.userRole,
    farmId: input.farmId,
    preferredLanguage,
    farms,
  };

  const agent = createConversationAgent(context);

  const result = await run(agent, input.message, {
    context,
    session,
  });

  const rawReply =
    typeof result.finalOutput === "string"
      ? result.finalOutput
      : JSON.stringify(result.finalOutput);

  return {
    reply: formatReply(rawReply),
    conversationId,
  };
}
