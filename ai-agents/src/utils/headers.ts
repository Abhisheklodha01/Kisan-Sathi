import type { FastifyRequest } from "fastify";

export type GatewayUser = {
  userId: number;
  email?: string;
  role?: string;
};

const USER_ID_HEADERS = ["x-user-id", "X-User-Id"] as const;
const USER_EMAIL_HEADERS = ["x-user-email", "X-User-Email"] as const;
const USER_ROLE_HEADERS = ["x-user-role", "X-User-Role"] as const;

function getHeader(
  request: FastifyRequest,
  names: readonly string[],
): string | undefined {
  for (const name of names) {
    const raw = request.headers[name];
    const value = Array.isArray(raw) ? raw[0] : raw;
    if (value) return value;
  }
  return undefined;
}

/**
 * Gateway validates JWT and forwards trusted user headers to downstream services.
 * Agents service reads user identity from those headers — no token parsing needed.
 */
export function resolveGatewayUser(
  request: FastifyRequest,
): GatewayUser | null {
  const userIdRaw = getHeader(request, USER_ID_HEADERS);
  if (!userIdRaw) return null;

  const userId = Number(userIdRaw);
  if (!Number.isInteger(userId) || userId <= 0) return null;

  return {
    userId,
    email: getHeader(request, USER_EMAIL_HEADERS),
    role: getHeader(request, USER_ROLE_HEADERS),
  };
}
