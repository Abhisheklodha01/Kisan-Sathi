import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Spinner } from "./ui/Spinner";

export function GuestRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, isReady, isAdmin } = useAuth();

  if (!isReady) {
    return <Spinner className="min-h-screen" />;
  }

  if (isAuthenticated) {
    return <Navigate to={isAdmin ? "/admin" : "/dashboard"} replace />;
  }

  return <>{children}</>;
}
