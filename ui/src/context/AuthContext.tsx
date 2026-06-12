import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { login as loginApi, register as registerApi } from "../api/auth";
import type { User } from "../types/api";
import {
  clearAuth,
  getStoredToken,
  getStoredUser,
  saveAuth,
} from "../utils/auth-storage";

type AuthContextValue = {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  isReady: boolean;
  login: (email: string, password: string) => Promise<User>;
  register: (payload: {
    name: string;
    email: string;
    phoneNumber: string;
    password: string;
    role: "USER" | "FARMER";
  }) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(() => getStoredUser());
  const [token, setToken] = useState<string | null>(() => getStoredToken());
  const [isReady, setIsReady] = useState(false);

  useEffect(() => {
    const storedUser = getStoredUser();
    const storedToken = getStoredToken();

    if (storedUser && storedToken) {
      setUser(storedUser);
      setToken(storedToken);
    } else {
      clearAuth();
      setUser(null);
      setToken(null);
    }

    setIsReady(true);
  }, []);

  const persist = useCallback((nextUser: User, nextToken: string) => {
    saveAuth(nextUser, nextToken);
    setUser(nextUser);
    setToken(nextToken);
  }, []);

  const login = useCallback(
    async (email: string, password: string) => {
      const { user: nextUser, token: nextToken } = await loginApi({
        email,
        password,
      });
      persist(nextUser, nextToken);
      return nextUser;
    },
    [persist],
  );

  const register = useCallback(
    async (payload: {
      name: string;
      email: string;
      phoneNumber: string;
      password: string;
      role: "USER" | "FARMER";
    }) => {
      const { user: nextUser, token: nextToken } = await registerApi({
        ...payload,
        status: "ACTIVE",
      });
      persist(nextUser, nextToken);
    },
    [persist],
  );

  const logout = useCallback(() => {
    clearAuth();
    setUser(null);
    setToken(null);
  }, []);

  const value = useMemo(
    () => ({
      user,
      token,
      isAuthenticated: !!user && !!token,
      isAdmin: user?.role?.toUpperCase() === "ADMIN",
      isReady,
      login,
      register,
      logout,
    }),
    [user, token, isReady, login, register, logout],
  );

  return (
    <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
