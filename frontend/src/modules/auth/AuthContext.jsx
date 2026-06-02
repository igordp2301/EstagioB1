import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { apiRequest } from "../../api/client";

const AuthContext = createContext(null);
const STORAGE_KEY = "crud-user-auth";

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    const rawValue = localStorage.getItem(STORAGE_KEY);
    return rawValue ? JSON.parse(rawValue) : { token: null, user: null };
  });

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
  }, [session]);

  const value = useMemo(
    () => ({
      token: session.token,
      user: session.user,
      isAuthenticated: Boolean(session.token),
      async login(credentials) {
        const response = await apiRequest("/auth/login", {
          method: "POST",
          body: JSON.stringify(credentials)
        });

        setSession({
          token: response.accessToken,
          user: response.usuario
        });
      },
      logout() {
        setSession({ token: null, user: null });
      }
    }),
    [session]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth precisa ser usado dentro de AuthProvider.");
  }
  return context;
}
