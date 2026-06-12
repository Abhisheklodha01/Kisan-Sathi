function trimTrailingSlash(value: string): string {
  return value.replace(/\/$/, "");
}

function portSuffix(protocol: string, port?: string): string {
  if (!port) {
    return protocol === "https" ? "" : ":8079";
  }
  if (protocol === "https" && port === "443") return "";
  if (protocol === "http" && port === "80") return "";
  return `:${port}`;
}

export function resolveKisansathiApiBaseUrl(): string {
  if (process.env.KISANSATHI_API_URL) {
    return trimTrailingSlash(process.env.KISANSATHI_API_URL);
  }

  const protocol = process.env.KISANSATHI_API_PROTOCOL ?? "http";
  const host = process.env.KISANSATHI_API_HOST ?? "localhost";
  const port =
    process.env.KISANSATHI_API_PORT ?? process.env.SERVER_PORT ?? "8079";
  const contextPath = trimTrailingSlash(
    process.env.KISANSATHI_CONTEXT_PATH ?? process.env.CONTEXT_PATH ?? "/kisansathi",
  );

  return `${protocol}://${host}${portSuffix(protocol, port)}${contextPath}/api/v1`;
}

export function resolveCorsOrigin(): string | string[] {
  if (process.env.CORS_ORIGIN) {
    return process.env.CORS_ORIGIN.split(",").map((origin) => origin.trim());
  }

  if (process.env.NETLIFY_URL) {
    return process.env.NETLIFY_URL;
  }

  const protocol = process.env.UI_PROTOCOL ?? "http";
  const host = process.env.UI_HOST ?? "localhost";
  const port = process.env.UI_PORT ?? process.env.VITE_PORT ?? "5173";
  return `${protocol}://${host}${portSuffix(protocol, port)}`;
}

export function resolveServerPort(): number {
  return Number(process.env.PORT ?? 3000);
}
