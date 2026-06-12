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

export function resolveApiBaseUrl(): string {
  const explicit = import.meta.env.VITE_API_BASE_URL;
  if (explicit) {
    return trimTrailingSlash(explicit);
  }

  const host = import.meta.env.VITE_API_HOST;
  if (host) {
    const protocol =
      import.meta.env.VITE_API_PROTOCOL ??
      (import.meta.env.PROD ? "https" : "http");
    const port = import.meta.env.VITE_API_PORT ?? import.meta.env.SERVER_PORT;
    const contextPath = trimTrailingSlash(
      import.meta.env.VITE_CONTEXT_PATH ?? "/kisansathi",
    );
    return `${protocol}://${host}${portSuffix(protocol, port)}${contextPath}/api/v1`;
  }

  if (import.meta.env.PROD) {
    throw new Error(
      "Missing VITE_API_BASE_URL for production. Set it in Netlify environment variables.",
    );
  }

  const contextPath = trimTrailingSlash(
    import.meta.env.VITE_CONTEXT_PATH ?? "/kisansathi",
  );
  return `${contextPath}/api/v1`;
}

export function resolveHealthUrl(): string {
  return `${resolveApiBaseUrl()}/health`;
}
