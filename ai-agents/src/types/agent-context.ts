import type { Farm } from "./farm";

export type AgentContext = {
  userId: number;
  userEmail?: string;
  userRole?: string;
  farmId?: number;
  preferredLanguage?: string;
  farms: Farm[];
};
