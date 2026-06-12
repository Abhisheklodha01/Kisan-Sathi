export type ChatRequest = {
  message: string;
  farmId?: number;
  conversationId?: string;
};

export type ChatResponseData = {
  reply: string;
  conversationId: string;
};
