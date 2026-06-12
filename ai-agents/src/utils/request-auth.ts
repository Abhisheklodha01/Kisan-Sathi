import { AsyncLocalStorage } from "node:async_hooks";

export type RequestAuthContext = {
  authorization?: string;
};

const storage = new AsyncLocalStorage<RequestAuthContext>();

export function runWithRequestAuth<T>(
  context: RequestAuthContext,
  fn: () => Promise<T>,
): Promise<T> {
  return storage.run(context, fn);
}

export function getRequestAuthorization(): string | undefined {
  return storage.getStore()?.authorization;
}

export function buildApiHeaders(
  extra: Record<string, string> = {},
): Record<string, string> {
  const headers: Record<string, string> = {
    Accept: "application/json",
    ...extra,
  };
  const authorization = getRequestAuthorization();
  if (authorization) {
    headers.Authorization = authorization;
  }
  return headers;
}
