import axios from "axios";
import { resolveApiBaseUrl } from "../config/env";
import { clearAuth, getStoredToken } from "../utils/auth-storage";

const API_BASE_URL = resolveApiBaseUrl();

const PUBLIC_PATHS = ["/", "/login", "/register", "/insights"];

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    Accept: "application/json",
    "Content-Type": "application/json",
  },
});

apiClient.interceptors.request.use((config) => {
  const token = getStoredToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      clearAuth();
      const path = window.location.pathname;
      const isPublic = PUBLIC_PATHS.some(
        (p) => path === p || path.startsWith(`${p}/`),
      );
      if (!isPublic && path !== "/login") {
        window.location.href = "/login";
      }
    }
    return Promise.reject(error);
  },
);
