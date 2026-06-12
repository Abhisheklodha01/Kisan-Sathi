import { apiClient } from "./client";
import type { ApiResponse, User } from "../types/api";

type LoginPayload = {
  email: string;
  password: string;
};

type RegisterPayload = {
  name: string;
  email: string;
  phoneNumber: string;
  password: string;
  role: string;
  status: string;
};

export async function login(
  payload: LoginPayload,
): Promise<{ user: User; token: string }> {
  const { data } = await apiClient.post<ApiResponse<User>>(
    "/users/login",
    payload,
  );

  if (!data.access_token || !data.data) {
    throw new Error(data.message || "Login failed");
  }

  return { user: data.data, token: data.access_token };
}

export async function register(
  payload: RegisterPayload,
): Promise<{ user: User; token: string }> {
  const { data } = await apiClient.post<ApiResponse<User>>(
    "/users/register",
    payload,
  );

  if (!data.access_token || !data.data) {
    throw new Error(data.message || "Registration failed");
  }

  return { user: data.data, token: data.access_token };
}
