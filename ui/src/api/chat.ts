import { apiClient } from "./client";
import type { ApiResponse } from "../types/api";

const CHAT_TIMEOUT_MS = 5 * 60 * 1000;

type ChatResponseData = {
  reply: string;
  conversationId: string;
};

export async function sendChatMessage(payload: {
  message: string;
  farmId?: number;
  conversationId?: string;
}): Promise<ChatResponseData> {
  const { data } = await apiClient.post<ApiResponse<ChatResponseData>>(
    "/agents/chat",
    payload,
    { timeout: CHAT_TIMEOUT_MS },
  );

  if (!data.data) {
    throw new Error(data.message || "Failed to get response");
  }

  return data.data;
}
