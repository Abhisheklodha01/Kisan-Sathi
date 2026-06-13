const API_BASE_URL = "https://kisansathi.duckdns.org/api/v1";

export function resolveApiBaseUrl(): string {
  return API_BASE_URL;
}

export function resolveHealthUrl(): string {
  return `${API_BASE_URL}/health`;
}
