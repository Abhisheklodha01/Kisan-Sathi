import type { FastifyInstance, FastifyReply, FastifyRequest } from "fastify";
import { handleChat } from "../services/chat-service";
import type { ApiResponse } from "../types/api";
import type { ChatRequest, ChatResponseData } from "../types/chat";
import { resolveGatewayUser } from "../utils/headers";
import { runWithRequestAuth } from "../utils/request-auth";

export async function registerChatRoutes(app: FastifyInstance): Promise<void> {
  app.post<{
    Body: ChatRequest;
  }>("/api/v1/agents/chat", async (request, reply) => {
    return handleChatRequest(request, reply);
  });
}

async function handleChatRequest(
  request: FastifyRequest<{ Body: ChatRequest }>,
  reply: FastifyReply,
): Promise<ApiResponse<ChatResponseData>> {
  const gatewayUser = resolveGatewayUser(request);

  if (!gatewayUser) {
    reply.code(401);
    return {
      code: 401,
      message:
        "Missing user identity. Request must go through API gateway with a valid token.",
      data: null,
    };
  }

  const { message, farmId, conversationId } = request.body ?? {};

  if (!message || typeof message !== "string" || !message.trim()) {
    reply.code(400);
    return {
      code: 400,
      message: "message is required",
      data: null,
    };
  }

  const authorization = resolveAuthorizationHeader(request);

  try {
    const data = await runWithRequestAuth({ authorization }, () =>
      handleChat({
        message: message.trim(),
        farmId,
        conversationId,
        userId: gatewayUser.userId,
        userEmail: gatewayUser.email,
        userRole: gatewayUser.role,
      }),
    );

    return {
      code: 200,
      message: "Chat response generated",
      data,
    };
  } catch (error) {
    request.log.error(error);
    reply.code(500);
    return {
      code: 500,
      message:
        error instanceof Error ? error.message : "Failed to generate response",
      data: null,
    };
  }
}

function resolveAuthorizationHeader(
  request: FastifyRequest<{ Body: ChatRequest }>,
): string | undefined {
  const raw = request.headers.authorization;
  if (typeof raw === "string" && raw.trim()) {
    return raw.trim();
  }
  if (Array.isArray(raw) && raw[0]?.trim()) {
    return raw[0].trim();
  }
  return undefined;
}
