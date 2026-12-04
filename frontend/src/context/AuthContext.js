import React, { createContext, useState, useEffect } from "react";
import api, { getToken, setToken, clearToken } from "../services/api";

export const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  // true until we know whether a saved token is still valid
  const [checking, setChecking] = useState(Boolean(getToken()));
  const [loading, setLoading] = useState(false);

  // Restore the login after a page refresh
  useEffect(() => {
    const onLogout = () => setUser(null);
    window.addEventListener("auth:logout", onLogout);

    if (getToken()) {
      api
        .get("/auth/profile/me")
        .then((res) => setUser(res.data))
        .catch(() => setUser(null))
        .finally(() => setChecking(false));
    }

    return () => window.removeEventListener("auth:logout", onLogout);
  }, []);

  const login = async (email, password) => {
    setLoading(true);
    try {
      const res = await api.post("/auth/login", { email, password });
      setToken(res.data.token);
      setUser(res.data.user);
      return true;
    } catch (err) {
      if (err.response?.status === 401 || err.response?.status === 400) return false;
      throw err;
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    clearToken();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, checking, login, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
};
