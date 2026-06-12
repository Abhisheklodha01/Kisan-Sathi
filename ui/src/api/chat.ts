import { apiClient } from "./client";
import type { ApiResponse } from "../types/api";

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
  );

  if (!data.data) {
    throw new Error(data.message || "Failed to get response");
  }

  return data.data;
}
