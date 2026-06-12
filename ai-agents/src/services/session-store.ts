import { MemorySession } from "@openai/agents";
import { randomUUID } from "node:crypto";

const sessions = new Map<string, MemorySession>();

export function getOrCreateSession(conversationId?: string): {
  conversationId: string;
  session: MemorySession;
} {
  if (conversationId && sessions.has(conversationId)) {
    return {
      conversationId,
      session: sessions.get(conversationId)!,
    };
  }

  const id = conversationId ?? randomUUID();
  const session = new MemorySession({ sessionId: id });
  sessions.set(id, session);

  return { conversationId: id, session };
}
