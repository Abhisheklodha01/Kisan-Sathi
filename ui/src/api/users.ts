import { apiClient } from "./client";
import type { ApiResponse, User } from "../types/api";

type CreateAdminUserPayload = {
  name: string;
  email: string;
  phoneNumber: string;
  password: string;
};

export async function createAdminUser(
  payload: CreateAdminUserPayload,
): Promise<User> {
  const { data } = await apiClient.post<ApiResponse<User>>(
    "/users/admin/create",
    payload,
  );

  if (!data.data) {
    throw new Error(data.message || "Failed to create admin user");
  }

  return data.data;
}
