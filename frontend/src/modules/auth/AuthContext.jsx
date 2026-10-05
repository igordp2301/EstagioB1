import { createContext, useContext, useMemo, useState } from "react";
import { apiRequest, setAuthToken } from "../../api/client";

const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [session, setSession] = useState({ token: null, user: null });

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

        const nextSession = {
          token: response.accessToken,
          user: response.usuario
        };
        setAuthToken(nextSession.token);
        setSession(nextSession);
        return response;
      },
      logout() {
        setAuthToken(null);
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
